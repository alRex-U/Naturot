package org.alrex.naturot.mixin.common;

import net.minecraft.command.ICommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.util.Direction;
import net.minecraft.util.INameable;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.extensions.IForgeEntity;
import org.alrex.naturot.common.rotation.EulerRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin extends CapabilityProvider<Entity> implements INameable, ICommandSource, IForgeEntity {
    @Shadow protected boolean onGround;

    @Shadow public abstract Vector3d getDeltaMovement();

    @Shadow public abstract void move(MoverType p_213315_1_, Vector3d p_213315_2_);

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
    public void onMoveHead(MoverType moverType, Vector3d movement, CallbackInfo ci){
        naturot$oldVerticalCollision = verticalCollision;
        naturot$oldHorizontalCollision = horizontalCollision;
    }
    @Inject(method = "move",at= @At(value = "RETURN"))
    public void onMoveReturn(MoverType moverType, Vector3d movement, CallbackInfo ci){
        if (!(this instanceof IEulerRotatable)) return;
        if (!naturot$oldVerticalCollision && verticalCollision) {
            EulerRotation rotation = ((IEulerRotatable) this).getRotation();
            if (rotation!=null) {
                rotation.collidesPlane(onGround ? Direction.DOWN: Direction.UP);
            }
        }else if (!naturot$oldHorizontalCollision && horizontalCollision){
            Vector3d deltaMovement=getDeltaMovement();
            if (Math.abs(movement.x())>1e-4 && Math.abs(deltaMovement.x())<=1e-4){
                EulerRotation rotation = ((IEulerRotatable) this).getRotation();
                if (rotation!=null) {
                    rotation.collidesPlane(movement.x() > 0 ? Direction.EAST : Direction.WEST);
                }
            }else if (Math.abs(movement.z())>1e-4 && Math.abs(deltaMovement.z())<=1e-4){
                EulerRotation rotation = ((IEulerRotatable) this).getRotation();
                if (rotation!=null) {
                    rotation.collidesPlane(movement.z() > 0 ? Direction.SOUTH : Direction.NORTH);
                }
            }
        }
    }
}
