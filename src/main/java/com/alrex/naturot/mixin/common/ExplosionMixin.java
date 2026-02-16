package com.alrex.naturot.mixin.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import com.alrex.naturot.util.EntityUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Explosion.class)
public class ExplosionMixin {
    @Redirect(method = "explode",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void onSetDeltaMovement(Entity instance, Vec3 movement){
        instance.setDeltaMovement(movement);
        if (instance instanceof IEulerRotatable){
            EntityUtils.applyBasicRotation(instance,movement);
        }
    }
}
