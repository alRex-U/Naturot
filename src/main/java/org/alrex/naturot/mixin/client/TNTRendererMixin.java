package org.alrex.naturot.mixin.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.block.Blocks;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.TNTMinecartRenderer;
import net.minecraft.client.renderer.entity.TNTRenderer;
import net.minecraft.entity.item.TNTEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import org.alrex.naturot.common.rotation.EulerRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TNTRenderer.class)
public abstract class TNTRendererMixin extends EntityRenderer<TNTEntity> {
    protected TNTRendererMixin(EntityRendererManager p_i46179_1_) {
        super(p_i46179_1_);
    }

    @Inject(method = "render(Lnet/minecraft/entity/item/TNTEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V",at=@At("HEAD"),cancellable = true)
    public void onRender(TNTEntity entity, float p_225623_2_, float partialTick, MatrixStack matrixStack, IRenderTypeBuffer renderTypeBuffer, int packedLight, CallbackInfo ci){
        if (!(entity instanceof IEulerRotatable))return;
        EulerRotation rotation=((IEulerRotatable) entity).getRotation();
        if (rotation == null)return;

        matrixStack.pushPose();
        matrixStack.translate(0.0, 0.5, 0.0);
        int life=entity.getLife();
        if (life - partialTick + 1.0f < 10.0F) {
            float inflationFactor = 1.0f - (life - partialTick + 1.0f) / 10.0f;
            inflationFactor = MathHelper.clamp(inflationFactor, 0.0f, 1.0f);
            inflationFactor *= inflationFactor * inflationFactor;
            float scaleFactor = 1.0f + inflationFactor * 0.3f;
            matrixStack.scale(scaleFactor, scaleFactor, scaleFactor);
        }

        matrixStack.mulPose(rotation.getRotation(partialTick));
        matrixStack.translate(-0.5, -0.5, -0.5);
        TNTMinecartRenderer.renderWhiteSolidBlock(Blocks.TNT.defaultBlockState(), matrixStack, renderTypeBuffer, packedLight, life / 5 % 2 == 0);
        matrixStack.popPose();
        super.render(entity, p_225623_2_, partialTick, matrixStack, renderTypeBuffer, packedLight);

        ci.cancel();
    }
}
