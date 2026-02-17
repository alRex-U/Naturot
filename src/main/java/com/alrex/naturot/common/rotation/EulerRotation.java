package com.alrex.naturot.common.rotation;

import com.mojang.math.Axis;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.alrex.naturot.NaturotConfig;
import com.alrex.naturot.util.MathUtils;
import com.alrex.naturot.util.VecUtils;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.Random;

public class EulerRotation{
    // must be used to rotate along X -> Y -> Z axis

    public static EulerRotation withNoRotation(){
        return new EulerRotation(new AxisAngle4f(0, 1,0,0));
    }
    public static EulerRotation withRandomSlowRotation(RandomSource rand){
        float angularVelocity=(float) (rand.nextDouble() * NaturotConfig.Server.DEFAULT_ROTATION_VELOCITY.get());
        Vector3f axis=VecUtils.getRandomUnit(rand);
        return new EulerRotation(new AxisAngle4f(angularVelocity,axis));
    }

    private EulerRotation(AxisAngle4f initialRotation){
        this.rotation=initialRotation;
    }

    private float xRot;
    private float xRotO;
    private float yRot;
    private float yRotO;
    private float zRot;
    private float zRotO;
    private AxisAngle4f rotation;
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
    public Quaternionf getRotation(){
        Quaternionf rotation=
                Axis.ZP.rotation(zRot);
        rotation.mul(
                Axis.YP.rotation(yRot));
        rotation.mul(
                Axis.XP.rotation(xRot));
        return rotation;
    }
    @OnlyIn(Dist.CLIENT)
    public Quaternionf getRotation(float partialTick){
        Quaternionf rotation=
                Axis.ZP.rotation(getZRot(partialTick));
        rotation.mul(
                Axis.YP.rotation(getYRot(partialTick)));
        rotation.mul(
                Axis.XP.rotation(getXRot(partialTick)));
        return rotation;
    }

    @OnlyIn(Dist.CLIENT)
    public void setRotation(Vector3f rotationAxis,float angularVelocity){
        setAngularVelocity(angularVelocity);
        setRotationAxis(rotationAxis);
    }
    public void setRotation(Vec3 rotationAxis, float angularVelocity){
        setAngularVelocity(angularVelocity);
        setRotationAxis(rotationAxis);
    }

    @OnlyIn(Dist.CLIENT)
    public void setRotationAxis(Vector3f rotationAxis) {
        rotationAxis = new Vector3f(rotationAxis);
        if (VecUtils.normalize(rotationAxis)){
            rotation.x=rotationAxis.x;
            rotation.y=rotationAxis.y;
            rotation.z=rotationAxis.z;
        }else {
            rotation.angle=0;
        }
    }
    public void setRotationAxis(Vec3 rotationAxis) {
        rotationAxis = rotationAxis.normalize();
        if (rotationAxis!=Vec3.ZERO){
            rotation.x=(float) rotationAxis.x;
            rotation.y=(float) rotationAxis.y;
            rotation.z=(float) rotationAxis.z;
        }else {
            rotation.angle=0;
        }
    }

    public Vector3f getRotationAxis() {
        return new Vector3f(rotation.x,rotation.y,rotation.z);
    }

    public void setAngularVelocity(float angularVelocity) {
        rotation.angle=angularVelocity;
    }

    public float getAngularVelocity() {
        return rotation.angle;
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
            friction = entity.level.getBlockState(pos).getFriction(entity.level, pos, entity);
        }else if (entity.isInWater()) {
            friction=0.9f;
        } else if (entity.isInLava()){
            friction=0.7f;
        }else{
            friction=0.995f;
        }
        setAngularVelocity(getAngularVelocity()*friction);
        tick();
    }

    public void collidesPlane(Direction collidedPlaneDirection){
        this.collidedPlaneDirection=collidedPlaneDirection;
    }

    @OnlyIn(Dist.CLIENT)
    private void rotateToFollowFlatPlane(Direction planeDirection){
        var currentRotation=getRotation();
        double cos=Double.NEGATIVE_INFINITY;
        Vec3 planeDirectionVec= VecUtils.toVector3d(planeDirection.getNormal());

        Vec3 touchingPlaneNormal=Vec3.ZERO;

        // Calculate which plane of this should be touch for given plane
        for (Direction originalDirection:Direction.values()){
            Vec3 directionVec= VecUtils.toVector3d(originalDirection.getNormal());
            Vec3 rotatedDirection= VecUtils.rotate(directionVec,currentRotation);
            double dot=rotatedDirection.dot(planeDirectionVec);
            if (dot > cos){
                cos=dot;
                touchingPlaneNormal=rotatedDirection;
            }
        }

        Vec3 rotationVec=touchingPlaneNormal.cross(planeDirectionVec);
        Vec3 rotationAxis=rotationVec.normalize();
        if (rotationVec == Vec3.ZERO)return;
        double rotationAngle=Math.asin(rotationVec.length());

        var rotation=new AxisAngle4f((float) rotationAngle,rotationAxis.toVector3f());

        //Rotate this to follow the plane
        applyRotation(rotation);

        Vector3f rotatedRotationAxis= VecUtils.rotate(getRotationAxis(),rotation);

        rotatedRotationAxis.mul(Math.abs(planeDirection.getStepX()),Math.abs(planeDirection.getStepY()),Math.abs(planeDirection.getStepZ()));
        double rotationDampingFactor=new Vec3(rotatedRotationAxis).length();
        setAngularVelocity((float) (getAngularVelocity() * rotationDampingFactor));
        setRotationAxis(rotationAxis);
    }

    private void updateAngle(){
        applyRotation(rotation);
    }

    private void applyRotation(AxisAngle4f rotation){
        applyRotation(new Quaternionf(rotation));
    }
    private void applyRotation(Quaternionf rotation){
        Quaternionf q=new Quaternionf();
        rotation.mul(getRotation(),q);

        yRot= (float) Math.asin(2*(-q.x()*q.z()+q.y()*q.w()));
        double cosY=Math.cos(yRot);
        if (Math.abs(cosY)>1e-4){
            xRot=(float) Math.atan2(
                    q.y()* q.z()+ q.x()* q.w(),
                    q.w()* q.w()+ q.z()* q.z()-0.5
            );
            zRot=(float) Math.atan2(
                    q.x()* q.y()+ q.z()* q.w(),
                    q.w()* q.w()+ q.x()* q.x()-0.5
            );
        }else {
            xRot=0;
            zRot=(float) Math.atan2(
                    -q.x()* q.y()+ q.z()* q.w(),
                    q.w()* q.w()+ q.y()* q.y()-0.5
            );
        }
    }

    public CompoundTag save(){
        CompoundTag tag=new CompoundTag();
        tag.putFloat("xRot",xRot);
        tag.putFloat("yRot",yRot);
        tag.putFloat("zRot",zRot);
        tag.putFloat("rAxisX",rotation.x);
        tag.putFloat("rAxisY",rotation.y);
        tag.putFloat("rAxisZ",rotation.z);
        tag.putFloat("rSpeed",rotation.angle);
        return tag;
    }
    public void load(Tag tag){
        if (!(tag instanceof CompoundTag nbt))return;

        if (nbt.contains("xRot"))xRot=xRotO=nbt.getFloat("xRot");
        if (nbt.contains("yRot"))yRot=yRotO=nbt.getFloat("yRot");
        if (nbt.contains("zRot"))zRot=zRotO=nbt.getFloat("zRot");
        if (nbt.contains("rAxisX") && nbt.contains("rAxisY") && nbt.contains("rAxisZ")){
            setRotationAxis(new Vec3(
                    nbt.getFloat("rAxisX"),
                    nbt.getFloat("rAxisY"),
                    nbt.getFloat("rAxisZ")
            ));
        }
        if (nbt.contains("rSpeed"))setAngularVelocity(nbt.getFloat("rSpeed"));
    }
}
