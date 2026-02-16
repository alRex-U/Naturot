package com.alrex.naturot.mixin.common;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import com.alrex.naturot.util.EntityUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Explosion.class)
public class ExplosionMixin {
    @Redirect(method = "explode",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setDeltaMovement(Lnet/minecraft/util/math/vector/Vector3d;)V"))
    private void onSetDeltaMovement(Entity instance, Vector3d movement){
        instance.setDeltaMovement(movement);
        if (instance instanceof IEulerRotatable){
            EntityUtils.applyBasicRotation(instance,movement);
        }
    }
}
