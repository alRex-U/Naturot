package com.alrex.naturot.mixin.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin extends Entity implements IEulerRotatable {

    public FallingBlockEntityMixin(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V",at=@At("TAIL"))
    private void onInit(EntityType<?> type, Level world, CallbackInfo ci){
        if (world.isClientSide()){
            naturot$rotation = EulerRotation.withRandomSlowRotation(world.getRandom());
        }
    }

    @Inject(method = "tick",at = @At("TAIL"))
    private void onTick(CallbackInfo ci){
        if (naturot$rotation != null)naturot$rotation.tick(this);
    }

    @Unique
    private EulerRotation naturot$rotation=null;

    @Nullable
    @Override
    public EulerRotation getRotation() {
        return naturot$rotation;
    }
}
