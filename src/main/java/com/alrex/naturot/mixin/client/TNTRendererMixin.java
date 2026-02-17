package com.alrex.naturot.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.PrimedTnt;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TntRenderer.class)
public abstract class TNTRendererMixin extends EntityRenderer<PrimedTnt> {
    @Shadow @Final private BlockRenderDispatcher blockRenderer;

    protected TNTRendererMixin(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/item/PrimedTnt;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),cancellable = true)
    public void onRender(PrimedTnt entity, float p_225623_2_, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, CallbackInfo ci){
        if (!(entity instanceof IEulerRotatable rotatable))return;
        EulerRotation rotation=rotatable.getRotation();
        if (rotation == null)return;

        poseStack.pushPose();
        poseStack.translate(0.0, 0.5, 0.0);

        int fuse=entity.getFuse();
        if (fuse - partialTick + 1.0f < 10.0F) {
            float inflationFactor = 1.0f - (fuse - partialTick + 1.0f) / 10.0f;
            inflationFactor = Mth.clamp(inflationFactor, 0.0f, 1.0f);
            inflationFactor *= inflationFactor * inflationFactor;
            float scaleFactor = 1.0f + inflationFactor * 0.3f;
            poseStack.scale(scaleFactor, scaleFactor, scaleFactor);
        }

        poseStack.mulPose(rotation.getRotation(partialTick));
        poseStack.translate(-0.5, -0.5, -0.5);
        TntMinecartRenderer.renderWhiteSolidBlock(
                blockRenderer,
                net.minecraft.world.level.block.Blocks.TNT.defaultBlockState(),
                poseStack,
                multiBufferSource,
                packedLight,
                fuse / 5 % 2 == 0
        );
        poseStack.popPose();
        super.render(entity, p_225623_2_, partialTick, poseStack, multiBufferSource, packedLight);

        ci.cancel();
    }
}
