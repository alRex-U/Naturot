package org.alrex.naturot.mixin.common;

import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.PistonTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import org.alrex.naturot.NaturotUtils;
import org.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PistonTileEntity.class)
public abstract class PistonTileEntityMixin extends TileEntity implements ITickableTileEntity {
    @Shadow public abstract Direction getMovementDirection();

    public PistonTileEntityMixin(TileEntityType<?> p_i48289_1_) {
        super(p_i48289_1_);
    }

    @Redirect(method = "moveCollidedEntities",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getPistonPushReaction()Lnet/minecraft/block/material/PushReaction;"))
    public PushReaction onPistonPushReaction(Entity instance){
        PushReaction reaction=instance.getPistonPushReaction();
        if (reaction==PushReaction.IGNORE)return reaction;

        if (instance instanceof IEulerRotatable){
            BlockPos pos=getBlockPos();
            Vector3d entityCenter=instance.getBoundingBox().getCenter();
            Direction direction=getMovementDirection();
            Vector3d directionVec=new Vector3d(direction.getStepX(),direction.getStepY(),direction.getStepZ()).normalize();
            Vector3d pushPos=new Vector3d(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5);
            Vector3d entityDistanceVec=entityCenter.subtract(pushPos);
            if (directionVec != Vector3d.ZERO && entityDistanceVec != Vector3d.ZERO){
                Vector3d rotationVec=directionVec.cross(entityDistanceVec);
                Vector3d rotationAxis=rotationVec.normalize();
                if (rotationAxis !=Vector3d.ZERO){
                    double angularVelocity= Math.min(entityDistanceVec.length(),1)*Math.PI/6.;
                    NaturotUtils.setRotation(instance,new Vector3f(rotationAxis),(float) angularVelocity);
                }
            }
        }
        return reaction;
    }
}
