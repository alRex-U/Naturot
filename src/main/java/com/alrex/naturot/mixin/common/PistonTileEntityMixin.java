package com.alrex.naturot.mixin.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import com.alrex.naturot.NaturotUtils;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(PistonMovingBlockEntity.class)
public abstract class PistonTileEntityMixin extends BlockEntity{
    public PistonTileEntityMixin(BlockEntityType<?> p_155228_, BlockPos p_155229_, BlockState p_155230_) {
        super(p_155228_, p_155229_, p_155230_);
    }

    @Unique
    @Nullable
    private static PistonMovingBlockEntity naturot$currentInstance=null;

    @Inject(method = "moveCollidedEntities",at=@At("HEAD"))
    private static void onMoveCollidedEntitiesHead(Level level, BlockPos blockPos, float p_155913_, PistonMovingBlockEntity thisEntity, CallbackInfo ci){
        naturot$currentInstance=thisEntity;
    }
    @Inject(method = "moveCollidedEntities",at=@At("RETURN"))
    private static void onMoveCollidedEntitiesReturn(Level level, BlockPos blockPos, float p_155913_, PistonMovingBlockEntity thisEntity, CallbackInfo ci){
        naturot$currentInstance=null;
    }

    @Redirect(method = "moveCollidedEntities",at= @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPistonPushReaction()Lnet/minecraft/world/level/material/PushReaction;"))
    private static PushReaction onGetPistonReaction(Entity instance){
        var reaction=instance.getPistonPushReaction();
        if (reaction == PushReaction.IGNORE)return reaction;
        var currentInstance=naturot$currentInstance;
        if (currentInstance != null){
            naturot$rotateEntity(currentInstance,instance);
        }

        return reaction;
    }

    @Unique
    private static void naturot$rotateEntity(PistonMovingBlockEntity instance,Entity target){
        if (target instanceof IEulerRotatable){
            BlockPos pos=instance.getBlockPos();
            var entityCenter=target.getBoundingBox().getCenter();
            Direction direction=instance.getMovementDirection();
            var directionVec=new Vec3(direction.getStepX(),direction.getStepY(),direction.getStepZ()).normalize();
            var pushPos=new Vec3(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5);
            var entityDistanceVec=entityCenter.subtract(pushPos);
            if (directionVec != Vec3.ZERO && entityDistanceVec != Vec3.ZERO){
                var rotationVec=directionVec.cross(entityDistanceVec);
                var rotationAxis=rotationVec.normalize();
                if (rotationAxis !=Vec3.ZERO){
                    double angularVelocity= Math.min(entityDistanceVec.length(),1)*Math.PI/6.;
                    NaturotUtils.setRotation(target,rotationAxis,(float) angularVelocity);
                }
            }
        }
    }
}
