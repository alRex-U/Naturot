package com.alrex.naturot.mixin.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.crash.ReportedException;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Vector3i;
import net.minecraft.world.IBlockDisplayReader;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.model.data.EmptyModelData;
import net.minecraftforge.client.model.data.IModelData;
import com.alrex.naturot.Naturot;
import com.alrex.naturot.client.render.CachedShade;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;
import com.alrex.naturot.util.VecUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.BitSet;
import java.util.List;
import java.util.Random;

@Mixin(FallingBlockRenderer.class)
public abstract class FallingBlockRendererMixin extends EntityRenderer<FallingBlockEntity> {
    protected FallingBlockRendererMixin(EntityRendererManager p_i46179_1_) {
        super(p_i46179_1_);
    }

    @Inject(method = "render(Lnet/minecraft/entity/item/FallingBlockEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V",at=@At("HEAD"),cancellable = true)
    public void onRender(FallingBlockEntity entity, float p_225623_2_, float partialTick, MatrixStack matrixStack, IRenderTypeBuffer renderTypeBuffer, int packedLight, CallbackInfo ci) {
        if (!(entity instanceof IEulerRotatable))return;
        EulerRotation eulerRotation=((IEulerRotatable)entity).getRotation();
        if (eulerRotation == null)return;

        BlockState blockstate = entity.getBlockState();
        if (blockstate.getRenderShape() == BlockRenderType.MODEL) {
            World world = entity.getLevel();
            if (blockstate != world.getBlockState(entity.blockPosition())
                    && blockstate.getRenderShape() != BlockRenderType.INVISIBLE
            ) {
                matrixStack.pushPose();
                BlockPos blockpos = new BlockPos(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
                Quaternion rotation=eulerRotation.getRotation(partialTick);

                matrixStack.translate(0,0.5,0);
                matrixStack.mulPose(rotation);
                matrixStack.translate(-0.5, -0.5, -0.5);
                BlockRendererDispatcher blockrendererdispatcher = Minecraft.getInstance().getBlockRenderer();
                CachedShade cachedShade = new CachedShade(world);

                for(RenderType renderType:RenderType.chunkBufferLayers()){
                    if (RenderTypeLookup.canRenderInLayer(blockstate, renderType)) {
                        ForgeHooksClient.setRenderLayer(renderType);
                        naturot$renderBlockModel(
                                blockrendererdispatcher.getModelRenderer(),
                                world,
                                blockrendererdispatcher.getBlockModel(blockstate),
                                blockstate,
                                blockpos,
                                rotation,
                                matrixStack,
                                renderTypeBuffer.getBuffer(renderType),
                                new Random(),
                                blockstate.getSeed(entity.getStartPos()),
                                OverlayTexture.NO_OVERLAY,
                                cachedShade
                        );
                    }
                }

                ForgeHooksClient.setRenderLayer((RenderType)null);
                matrixStack.popPose();
                super.render(entity, p_225623_2_, partialTick, matrixStack, renderTypeBuffer, packedLight);
            }
        }

        ci.cancel();
    }

    @Unique
    private void naturot$renderBlockModel(
            BlockModelRenderer modelRenderer,
            IBlockDisplayReader blockDisplayReader,
            IBakedModel bakedModel,
            BlockState blockState,
            BlockPos blockPos,
            Quaternion rotation,
            MatrixStack matrixStack,
            IVertexBuilder vertexBuilder,
            Random rand,
            long blockStateSeed,
            int combinedOverlayIn,
            CachedShade cachedShade
    ){

        boolean flag = Minecraft.useAmbientOcclusion() && blockState.getLightValue(blockDisplayReader, blockPos) == 0 && bakedModel.useAmbientOcclusion();
        Vector3d vector3d = blockState.getOffset(blockDisplayReader, blockPos);
        matrixStack.translate(vector3d.x, vector3d.y, vector3d.z);
        IModelData modelData = bakedModel.getModelData(blockDisplayReader, blockPos, blockState, EmptyModelData.INSTANCE);

        try {
            this.naturot$renderBlock(
                    modelRenderer,
                    blockDisplayReader,
                    bakedModel,
                    blockState,
                    blockPos,
                    rotation,
                    matrixStack,
                    vertexBuilder,
                    rand,
                    blockStateSeed,
                    combinedOverlayIn,
                    modelData,
                    cachedShade
            );
        } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.forThrowable(throwable, "Rendering Rotatable Falling Block by "+ Naturot.MOD_ID);
            CrashReportCategory crashreportcategory = crashreport.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails(crashreportcategory, blockPos, blockState);
            crashreportcategory.setDetail("Using AO", flag);
            crashreportcategory.setDetail("Overridden by ", Naturot.MOD_ID);
            throw new ReportedException(crashreport);
        }
    }

    @Unique
    private void naturot$renderBlock(
            BlockModelRenderer modelRenderer,
            IBlockDisplayReader blockDisplayReader,
            IBakedModel bakedModel,
            BlockState blockState,
            BlockPos blockPos,
            Quaternion rotation,
            MatrixStack matrixStack,
            IVertexBuilder vertexBuilder,
            Random random,
            long blockSeed,
            int combinedOverlayIn,
            IModelData modelData,
            CachedShade cachedShade
    ){
        Direction[] directions=Direction.values();
        for (int i=0;i<=directions.length;i++){
            Direction direction= i<directions.length ? directions[i]: null;
            random.setSeed(blockSeed);
            List<BakedQuad> bakedQuads = bakedModel.getQuads(blockState, direction, random, modelData);
            if (bakedQuads.isEmpty())continue;

            this.naturot$renderBlockFace(
                    modelRenderer,
                    blockDisplayReader,
                    blockState,
                    blockPos,
                    rotation,
                    combinedOverlayIn,
                    matrixStack,
                    vertexBuilder,
                    bakedQuads,
                    cachedShade
            );
        }
    }

    @Unique
    private void naturot$renderBlockFace(
            BlockModelRenderer modelRenderer,
            IBlockDisplayReader blockDisplayReader,
            BlockState blockState,
            BlockPos blockPos,
            Quaternion rotation,
            int combinedOverlayIn,
            MatrixStack matrixStack,
            IVertexBuilder vertexBuilder,
            List<BakedQuad> bakedQuads,
            CachedShade cachedShade
    ) {
        for(BakedQuad bakedQuad:bakedQuads) {
            float shadeFactor;
            Direction originalDirection = bakedQuad.getDirection();
            Direction actualDirection=originalDirection;
            if (originalDirection != null) {
                Vector3i originalNormal = originalDirection.getNormal();
                Vector3f rotatedNormal= VecUtils.rotate(VecUtils.toVector3f(originalNormal), rotation);
                actualDirection=Direction.getNearest(rotatedNormal.x(),rotatedNormal.y(),rotatedNormal.z());
                shadeFactor = cachedShade.getShade(rotatedNormal, bakedQuad.isShade());
            }else {
                shadeFactor = cachedShade.getDefault();
            }

            BitSet output = new BitSet(2);
            modelRenderer.calculateShape(blockDisplayReader, blockState, blockPos, bakedQuad.getVertices(), actualDirection, (float[]) null, output);
            BlockPos lightnessBlockPos = output.get(0) ? blockPos.relative(actualDirection) : blockPos;
            int lightColor = WorldRenderer.getLightColor(blockDisplayReader, blockState, lightnessBlockPos);

            modelRenderer.putQuadData(
                    blockDisplayReader,
                    blockState,
                    blockPos,
                    vertexBuilder,
                    matrixStack.last(),
                    bakedQuad,
                    shadeFactor, shadeFactor, shadeFactor, shadeFactor,
                    lightColor, lightColor, lightColor, lightColor,
                    combinedOverlayIn
            );
        }
    }
}
