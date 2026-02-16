package com.alrex.naturot.common.rotation;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.alrex.naturot.NaturotConfig;
import com.alrex.naturot.util.MathUtils;
import com.alrex.naturot.util.VecUtils;

import javax.annotation.Nullable;
import java.util.Random;

public class EulerRotation{
    // must be used to rotate along X -> Y -> Z axis

    public static EulerRotation withNoRotation(){
        return new EulerRotation(Vector3f.XP.copy());
    }
    public static EulerRotation withRandomSlowRotation(Random rand){
        EulerRotation rotation=new EulerRotation(VecUtils.getRandomUnit(rand));
        rotation.setAngularVelocity((float) (rand.nextDouble() * NaturotConfig.Server.DEFAULT_ROTATION_VELOCITY.get()));
        return rotation;
    }

    private EulerRotation(Vector3f rotationAxis){
        this.rotationAxis=rotationAxis;
    }

    private float xRot;
    private float xRotO;
    private float yRot;
    private float yRotO;
    private float zRot;
    private float zRotO;
    private Vector3f rotationAxis;
    private float angularVelocity;
    @Nullable
    private Direction collidedPlaneDirection=null;

    public float getXRot(float partialTick){
        return (float) MathUtils.rotLerp(partialTick,xRotO,xRot);
    }

    public float getYRot(float partialTick){
        return (float) MathUtils.rotLerp(partialTick,yRotO,yRot);
    }

    public float getZRot(float partialTick){
        return (float) MathUtils.rotLerp(partialTick,zRotO,zRot);
    }

    @OnlyIn(Dist.CLIENT)
    public Quaternion getRotation(){
        Quaternion rotation=
                Vector3f.ZP.rotation(zRot);
        rotation.mul(
                Vector3f.YP.rotation(yRot));
        rotation.mul(
                Vector3f.XP.rotation(xRot));
        return rotation;
    }
    @OnlyIn(Dist.CLIENT)
    public Quaternion getRotation(float partialTick){
        Quaternion rotation=
                Vector3f.ZP.rotation(getZRot(partialTick));
        rotation.mul(
                Vector3f.YP.rotation(getYRot(partialTick)));
        rotation.mul(
                Vector3f.XP.rotation(getXRot(partialTick)));
        return rotation;
    }

    @OnlyIn(Dist.CLIENT)
    public void setRotation(Vector3f rotationAxis,float angularVelocity){
        setAngularVelocity(angularVelocity);
        setRotationAxis(rotationAxis);
    }
    public void setRotation(Vector3d rotationAxis,float angularVelocity){
        setAngularVelocity(angularVelocity);
        setRotationAxis(rotationAxis);
    }

    @OnlyIn(Dist.CLIENT)
    public void setRotationAxis(Vector3f rotationAxis) {
        this.rotationAxis = rotationAxis.copy();
        if (!this.rotationAxis.normalize()){
            this.rotationAxis=Vector3f.XP.copy();
            angularVelocity=0;
        }
    }
    public void setRotationAxis(Vector3d rotationAxis) {
        rotationAxis = rotationAxis.normalize();
        if (rotationAxis==Vector3d.ZERO){
            this.rotationAxis=Vector3f.XP.copy();
            angularVelocity=0;
        }else {
            this.rotationAxis=new Vector3f(rotationAxis);
        }
    }

    public Vector3f getRotationAxis() {
        return rotationAxis.copy();
    }

    public void setAngularVelocity(float angularVelocity) {
        this.angularVelocity = angularVelocity;
    }

    public float getAngularVelocity() {
        return angularVelocity;
    }

    private void tick(){
        xRotO=xRot;
        yRotO=yRot;
        zRotO=zRot;
        if (collidedPlaneDirection != null){
            rotateToFollowFlatPlane(collidedPlaneDirection);
            collidedPlaneDirection=null;
        }
        updateAngle();
    }

    public void tick(Entity entity) {
        if (!entity.level.isClientSide())return;
        float friction;
        if (entity.isOnGround()){
            BlockPos pos= entity.getBlockPosBelowThatAffectsMyMovement();
            friction = entity.level.getBlockState(pos).getSlipperiness(entity.level, pos, entity);
        }else if (entity.isInWater()) {
            friction=0.9f;
        } else if (entity.isInLava()){
            friction=0.7f;
        }else{
            friction=0.995f;
        }
        angularVelocity*=friction;
        tick();
    }

    public void collidesPlane(Direction collidedPlaneDirection){
        this.collidedPlaneDirection=collidedPlaneDirection;
    }

    @OnlyIn(Dist.CLIENT)
    private void rotateToFollowFlatPlane(Direction planeDirection){
        Quaternion currentRotation=getRotation();
        double cos=Double.NEGATIVE_INFINITY;
        Vector3d planeDirectionVec= VecUtils.toVector3d(planeDirection.getNormal());

        Vector3d touchingPlaneNormal=Vector3d.ZERO;

        // Calculate which plane of this should be touch for given plane
        for (Direction originalDirection:Direction.values()){
            Vector3d directionVec= VecUtils.toVector3d(originalDirection.getNormal());
            Vector3d rotatedDirection= VecUtils.rotate(directionVec,currentRotation);
            double dot=rotatedDirection.dot(planeDirectionVec);
            if (dot > cos){
                cos=dot;
                touchingPlaneNormal=rotatedDirection;
            }
        }

        Vector3d rotationVec=touchingPlaneNormal.cross(planeDirectionVec);
        Vector3d rotationAxis=rotationVec.normalize();
        if (rotationVec == Vector3d.ZERO)return;
        double rotationAngle=Math.asin(rotationVec.length());

        Quaternion rotation=new Vector3f(rotationAxis).rotation((float) rotationAngle);

        //Rotate this to follow the plane
        applyRotation(rotation);

        Vector3f rotatedRotationAxis= VecUtils.rotate(this.rotationAxis,rotation);

        rotatedRotationAxis.mul(Math.abs(planeDirection.getStepX()),Math.abs(planeDirection.getStepY()),Math.abs(planeDirection.getStepZ()));
        double rotationDampingFactor=new Vector3d(rotatedRotationAxis).length();
        if (rotatedRotationAxis.normalize()) {
            this.rotationAxis = rotatedRotationAxis;
            setAngularVelocity((float) (getAngularVelocity() * rotationDampingFactor));
        }else {
            setAngularVelocity(0);
        }
    }

    private void updateAngle(){
        applyRotation(rotationAxis.rotation(angularVelocity));
    }

    private void applyRotation(Quaternion rotation){
        Quaternion q=rotation;
        q.mul(getRotation());

        yRot= (float) Math.asin(2*(-q.i()*q.k()+q.j()*q.r()));
        double cosY=Math.cos(yRot);
        if (Math.abs(cosY)>1e-4){
            xRot=(float) Math.atan2(
                    q.j()* q.k()+ q.i()* q.r(),
                    q.r()* q.r()+ q.k()* q.k()-0.5
            );
            zRot=(float) Math.atan2(
                    q.i()* q.j()+ q.k()* q.r(),
                    q.r()* q.r()+ q.i()* q.i()-0.5
            );
        }else {
            xRot=0;
            zRot=(float) Math.atan2(
                    -q.i()* q.j()+ q.k()* q.r(),
                    q.r()* q.r()+ q.j()* q.j()-0.5
            );
        }
    }

    public CompoundNBT save(){
        CompoundNBT tag=new CompoundNBT();
        tag.putFloat("xRot",xRot);
        tag.putFloat("yRot",yRot);
        tag.putFloat("zRot",zRot);
        tag.putFloat("rAxisX",rotationAxis.x());
        tag.putFloat("rAxisY",rotationAxis.y());
        tag.putFloat("rAxisZ",rotationAxis.z());
        tag.putFloat("rSpeed",angularVelocity);
        return tag;
    }
    public void load(INBT tag){
        if (!(tag instanceof CompoundNBT))return;
        CompoundNBT nbt=(CompoundNBT) tag;

        if (nbt.contains("xRot"))xRot=xRotO=nbt.getFloat("xRot");
        if (nbt.contains("yRot"))yRot=yRotO=nbt.getFloat("yRot");
        if (nbt.contains("zRot"))zRot=zRotO=nbt.getFloat("zRot");
        if (nbt.contains("rAxisX") && nbt.contains("rAxisY") && nbt.contains("rAxisZ")){
            setRotationAxis(new Vector3d(
                    nbt.getFloat("rAxisX"),
                    nbt.getFloat("rAxisY"),
                    nbt.getFloat("rAxisZ")
            ));
        }
        if (nbt.contains("rSpeed"))setAngularVelocity(nbt.getFloat("rSpeed"));
    }
}
