package net.vg.structurevoidable.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.vg.structurevoidable.block.entity.StructureVoidBlockEntity;
import net.vg.structurevoidable.config.ModConfigs;

import java.util.ArrayList;
import java.util.List;

public class StructureVoidBlockEntityRenderer implements BlockEntityRenderer<StructureVoidBlockEntity, StructureVoidBlockEntityRenderer.RenderState> {

    public static class RenderState extends BlockEntityRenderState {
        public boolean outlineVisible;
        public boolean displayBlock;
        public boolean fullBlockRender;
        public final List<Integer> colors = new ArrayList<>();
        public final List<Double> insets = new ArrayList<>();
        public double rangeSq;
        public String blockType;
        public final List<BlockPos> structureVoidPositions = new ArrayList<>();
        public Holder<Biome> biome;
        public CardinalLighting cardinalLighting;
        public LevelLightEngine lightEngine;
    }

    public StructureVoidBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(StructureVoidBlockEntity be, RenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(be, state, overlay);
        state.outlineVisible = VoidVisibility.shouldShow(be.getBlockPos());
        state.rangeSq = VoidVisibility.rangeSq();
        state.displayBlock = ModConfigs.DISPLAY_BLOCK;
        state.fullBlockRender = ModConfigs.FULL_BLOCK_RENDER;
        state.blockType = ModConfigs.BLOCK_TYPE;
        state.structureVoidPositions.clear();
        state.colors.clear();
        state.insets.clear();
        state.biome = null;
        state.cardinalLighting = null;
        state.lightEngine = null;

        if (be.getLevel() instanceof ClientLevel clientLevel) {
            BlockPos blockPos = be.getBlockPos();
            state.biome = clientLevel.getBiome(blockPos);
            state.cardinalLighting = clientLevel.cardinalLighting();
            state.lightEngine = clientLevel.getLightEngine();
            if (clientLevel.getBlockState(blockPos).is(Blocks.STRUCTURE_VOID)) {
                state.structureVoidPositions.add(blockPos.immutable());
                state.colors.add(VoidVisibility.color(blockPos));
                state.insets.add(VoidVisibility.inset(blockPos));
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        if (!state.outlineVisible) return;

        double distSq = state.blockPos.distToCenterSqr(cameraRenderState.pos.x, cameraRenderState.pos.y, cameraRenderState.pos.z);
        if (distSq > state.rangeSq) return;

        if (!state.displayBlock) {
            renderOutlines(state);
        } else {
            renderDisplayBlock(state, poseStack, nodeCollector);
        }
    }

    private void renderOutlines(RenderState state) {
        for (int i = 0; i < state.structureVoidPositions.size(); i++) {
            BlockPos pos = state.structureVoidPositions.get(i);
            double inset = state.insets.get(i);
            AABB box = inset <= 0.0 ? new AABB(pos) : new AABB(pos).deflate(inset);
            Gizmos.cuboid(box, GizmoStyle.stroke(state.colors.get(i)));
        }
    }

    private void renderDisplayBlock(RenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        if (state.cardinalLighting == null || state.lightEngine == null || state.biome == null) return;

        BlockState blockState = switch (state.blockType) {
            case "deepslate" -> Blocks.DEEPSLATE.defaultBlockState();
            case "dirt" -> Blocks.DIRT.defaultBlockState();
            case "netherrack" -> Blocks.NETHERRACK.defaultBlockState();
            case "endstone" -> Blocks.END_STONE.defaultBlockState();
            default -> Blocks.STONE.defaultBlockState();
        };

        MovingBlockRenderState movingState = new MovingBlockRenderState();
        movingState.blockState = blockState;
        movingState.biome = state.biome;
        movingState.cardinalLighting = state.cardinalLighting;
        movingState.lightEngine = state.lightEngine;

        for (BlockPos pos : state.structureVoidPositions) {
            movingState.blockPos = pos;
            movingState.randomSeedPos = pos;

            poseStack.pushPose();
            poseStack.translate(
                pos.getX() - state.blockPos.getX(),
                pos.getY() - state.blockPos.getY(),
                pos.getZ() - state.blockPos.getZ()
            );
            //? if >=26.2 {
            /*nodeCollector.submitMovingBlock(poseStack, movingState, 0);
            *///? } else {
            nodeCollector.submitMovingBlock(poseStack, movingState);
            //? }
            poseStack.popPose();
        }
    }
}
