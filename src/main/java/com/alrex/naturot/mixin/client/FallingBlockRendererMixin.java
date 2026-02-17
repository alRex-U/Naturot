package com.alrex.naturot.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import com.alrex.naturot.Naturot;
import com.alrex.naturot.client.render.CachedShade;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import com.alrex.naturot.util.VecUtils;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.BitSet;
import java.util.List;
import java.util.Random;

@Mixin(FallingBlockRenderer.class)
public abstract class FallingBlockRendererMixin extends EntityRenderer<FallingBlockEntity> {

    @Shadow @Final private BlockRenderDispatcher dispatcher;

    protected FallingBlockRendererMixin(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
    }

    @Unique
    private final RandomSource naturot$random =RandomSource.create();

    @Inject(method = "render(Lnet/minecraft/world/entity/item/FallingBlockEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),cancellable = true)
    public void onRender(FallingBlockEntity entity, float p_225623_2_, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, CallbackInfo ci) {
        if (!(entity instanceof IEulerRotatable rotatable))return;
        EulerRotation eulerRotation=rotatable.getRotation();
        if (eulerRotation == null)return;

        var blockstate = entity.getBlockState();
        if (blockstate.getRenderShape() == RenderShape.MODEL) {
            var world = entity.level();
            if (blockstate != world.getBlockState(entity.blockPosition())
                    && blockstate.getRenderShape() != RenderShape.INVISIBLE
            ) {
                poseStack.pushPose();
                var blockpos = new BlockPos(
                        Mth.floor(entity.getX()),
                        Mth.floor(entity.getBoundingBox().maxY),
                        Mth.floor(entity.getZ())
                );
                var rotation=eulerRotation.getRotation(partialTick);

                poseStack.translate(0,0.5,0);
                poseStack.mulPose(rotation);
                poseStack.translate(-0.5, -0.5, -0.5);
                var blockrendererdispatcher = Minecraft.getInstance().getBlockRenderer();
                BakedModel model = this.dispatcher.getBlockModel(blockstate);
                CachedShade cachedShade = new CachedShade(world);
                long blockSeed=blockstate.getSeed(entity.getStartPos());

                for(RenderType renderType:model.getRenderTypes(blockstate,RandomSource.create(blockSeed),ModelData.EMPTY)){
                    naturot$renderBlockModel(
                            blockrendererdispatcher.getModelRenderer(),
                            world,
                            blockrendererdispatcher.getBlockModel(blockstate),
                            blockstate,
                            blockpos,
                            rotation,
                            poseStack,
                            multiBufferSource.getBuffer(renderType),
                            RandomSource.create(),
                            blockSeed,
                            OverlayTexture.NO_OVERLAY,
                            cachedShade
                    );
                }

                poseStack.popPose();
                super.render(entity, p_225623_2_, partialTick, poseStack, multiBufferSource, packedLight);
            }
        }

        ci.cancel();
    }

    @Unique
    private void naturot$renderBlockModel(
            ModelBlockRenderer modelRenderer,
            BlockAndTintGetter blockAndTintGetter,
            BakedModel bakedModel,
            BlockState blockState,
            BlockPos blockPos,
            Quaternionf rotation,
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            RandomSource random,
            long blockSeed,
            int combinedOverlayIn,
            CachedShade cachedShade
    ){

        boolean flag = Minecraft.useAmbientOcclusion() && blockState.getLightEmission(blockAndTintGetter, blockPos) == 0 && bakedModel.useAmbientOcclusion();
        var vector3d = blockState.getOffset(blockAndTintGetter, blockPos);
        poseStack.translate(vector3d.x, vector3d.y, vector3d.z);
        var modelData = bakedModel.getModelData(blockAndTintGetter, blockPos, blockState, ModelData.EMPTY);

        try {
            this.naturot$renderBlock(
                    modelRenderer,
                    blockAndTintGetter,
                    bakedModel,
                    blockState,
                    blockPos,
                    rotation,
                    poseStack,
                    vertexConsumer,
                    random,
                    blockSeed,
                    combinedOverlayIn,
                    modelData,
                    cachedShade
            );
        } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.forThrowable(throwable, "Rendering Rotatable Falling Block by "+ Naturot.MOD_ID);
            CrashReportCategory crashreportcategory = crashreport.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails(crashreportcategory,blockAndTintGetter, blockPos, blockState);
            crashreportcategory.setDetail("Using AO", flag);
            crashreportcategory.setDetail("Overridden by ", Naturot.MOD_ID);
            throw new ReportedException(crashreport);
        }
    }

    @Unique
    private void naturot$renderBlock(
            ModelBlockRenderer modelRenderer,
            BlockAndTintGetter blockAndTintGetter,
            BakedModel bakedModel,
            BlockState blockState,
            BlockPos blockPos,
            Quaternionf rotation,
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            RandomSource random,
            long blockSeed,
            int combinedOverlayIn,
            ModelData modelData,
            CachedShade cachedShade
    ){
        var directions=Direction.values();
        for (int i=0;i<=directions.length;i++){
            var direction= i<directions.length ? directions[i]: null;
            random.setSeed(blockSeed);
            List<BakedQuad> bakedQuads = bakedModel.getQuads(blockState, direction, random, modelData,null);
            if (bakedQuads.isEmpty())continue;

            this.naturot$renderBlockFace(
                    modelRenderer,
                    blockAndTintGetter,
                    blockState,
                    blockPos,
                    rotation,
                    combinedOverlayIn,
                    poseStack,
                    vertexConsumer,
                    bakedQuads,
                    direction == null,
                    cachedShade
            );
        }
    }

    @Unique
    private void naturot$renderBlockFace(
            ModelBlockRenderer modelRenderer,
            BlockAndTintGetter blockAndTintGetter,
            BlockState blockState,
            BlockPos blockPos,
            Quaternionf rotation,
            int combinedOverlayIn,
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            List<BakedQuad> bakedQuads,
            boolean nullDirection,
            CachedShade cachedShade
    ) {
        for(BakedQuad bakedQuad:bakedQuads) {
            float shadeFactor;
            Direction originalDirection = bakedQuad.getDirection();
            Direction actualDirection=originalDirection;
            if (originalDirection != null) {
                var originalNormal = originalDirection.getNormal();
                var rotatedNormal= VecUtils.rotate(VecUtils.toVector3f(originalNormal), rotation);
                actualDirection=Direction.getNearest(rotatedNormal.x(),rotatedNormal.y(),rotatedNormal.z());
                shadeFactor = cachedShade.getShade(rotatedNormal, bakedQuad.isShade());
            }else {
                actualDirection=Direction.UP;
                shadeFactor = cachedShade.getDefault();
            }

            BitSet output = new BitSet(2);
            if (!nullDirection) {
                modelRenderer.calculateShape(blockAndTintGetter, blockState, blockPos, bakedQuad.getVertices(), actualDirection, (float[]) null, output);
            }
            BlockPos lightnessBlockPos = output.get(0) ? blockPos.relative(actualDirection) : blockPos;
            int lightColor = LevelRenderer.getLightColor(blockAndTintGetter, blockState, lightnessBlockPos);

            modelRenderer.putQuadData(
                    blockAndTintGetter,
                    blockState,
                    blockPos,
                    vertexConsumer,
                    poseStack.last(),
                    bakedQuad,
                    shadeFactor, shadeFactor, shadeFactor, shadeFactor,
                    lightColor, lightColor, lightColor, lightColor,
                    combinedOverlayIn
            );
        }
    }
}
