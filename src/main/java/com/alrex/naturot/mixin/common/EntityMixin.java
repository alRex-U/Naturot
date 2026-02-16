package com.alrex.naturot.mixin.common;

import net.minecraft.commands.CommandSource;
import net.minecraft.core.Direction;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.extensions.IForgeEntity;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin extends CapabilityProvider<Entity> implements Nameable, EntityAccess, CommandSource, IForgeEntity {
    @Shadow protected boolean onGround;

    @Shadow public abstract Vec3 getDeltaMovement();

    @Shadow public boolean horizontalCollision;

    @Shadow public boolean verticalCollision;

    protected EntityMixin(Class<Entity> baseClass) {
        super(baseClass);
    }

    @Unique
    private boolean naturot$oldVerticalCollision =false;
    @Unique
    private boolean naturot$oldHorizontalCollision =false;
    @Inject(method = "move",at= @At(value = "HEAD"))
    public void onMoveHead(MoverType moverType, Vec3 movement, CallbackInfo ci){
        naturot$oldVerticalCollision = verticalCollision;
        naturot$oldHorizontalCollision = horizontalCollision;
    }
    @Inject(method = "move",at= @At(value = "RETURN"))
    public void onMoveReturn(MoverType moverType, Vec3 movement, CallbackInfo ci){
        if (!(this instanceof IEulerRotatable rotatable)) return;
        if (!naturot$oldVerticalCollision && verticalCollision) {
            EulerRotation rotation = rotatable.getRotation();
            if (rotation!=null) {
                rotation.collidesPlane(onGround ? Direction.DOWN: Direction.UP);
            }
        }else if (!naturot$oldHorizontalCollision && horizontalCollision){
            var deltaMovement=getDeltaMovement();
            if (Math.abs(movement.x())>1e-4 && Math.abs(deltaMovement.x())<=1e-4){
                EulerRotation rotation = rotatable.getRotation();
                if (rotation!=null) {
                    rotation.collidesPlane(movement.x() > 0 ? Direction.EAST : Direction.WEST);
                }
            }else if (Math.abs(movement.z())>1e-4 && Math.abs(deltaMovement.z())<=1e-4){
                EulerRotation rotation = rotatable.getRotation();
                if (rotation!=null) {
                    rotation.collidesPlane(movement.z() > 0 ? Direction.SOUTH : Direction.NORTH);
                }
            }
        }
    }
}
