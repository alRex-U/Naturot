package com.alrex.naturot.mixin.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.world.World;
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
    public FallingBlockEntityMixin(EntityType<?> p_i48580_1_, World p_i48580_2_) {
        super(p_i48580_1_, p_i48580_2_);
    }

    @Inject(method = "<init>(Lnet/minecraft/entity/EntityType;Lnet/minecraft/world/World;)V",at=@At("TAIL"))
    private void onInit(EntityType<?> type, World world, CallbackInfo ci){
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
