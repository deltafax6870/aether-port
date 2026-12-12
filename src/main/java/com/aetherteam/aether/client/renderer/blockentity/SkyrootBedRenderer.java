package com.aetherteam.aether.client.renderer.blockentity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.utility.SkyrootBedBlock;
import com.aetherteam.aether.blockentity.AetherBlockEntityTypes;
import com.aetherteam.aether.blockentity.SkyrootBedBlockEntity;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BedRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.state.BedRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SkyrootBedRenderer implements BlockEntityRenderer<SkyrootBedBlockEntity, BedRenderState> {
    private static final Identifier BED_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/tiles/bed/skyroot_bed.png");
    private final Model.Simple headModel;
    private final Model.Simple footModel;

    public SkyrootBedRenderer(BlockEntityRendererProvider.Context context) {
        this.headModel = new Model.Simple(context.bakeLayer(AetherModelLayers.SKYROOT_BED_HEAD), RenderTypes::entitySolid);
        this.footModel = new Model.Simple(context.bakeLayer(AetherModelLayers.SKYROOT_BED_FOOT), RenderTypes::entitySolid);
    }

    @Override
    public BedRenderState createRenderState() {
        return new BedRenderState();
    }

    @Override
    public void extractRenderState(SkyrootBedBlockEntity bed, BedRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(bed, state, partialTicks, cameraPosition, breakProgress);
        BlockState blockstate = bed.getBlockState();
        if (blockstate.hasProperty(SkyrootBedBlock.FACING)) {
            state.facing = blockstate.getValue(SkyrootBedBlock.FACING);
        }
        if (blockstate.hasProperty(SkyrootBedBlock.PART)) {
            state.part = blockstate.getValue(SkyrootBedBlock.PART);
        }
        if (bed.getLevel() != null) {
            DoubleBlockCombiner.NeighborCombineResult<? extends SkyrootBedBlockEntity> combineResult = DoubleBlockCombiner.combineWithNeigbour(
                AetherBlockEntityTypes.SKYROOT_BED.get(),
                SkyrootBedBlock::getBlockType,
                SkyrootBedBlock::getConnectedDirection,
                ChestBlock.FACING,
                blockstate,
                bed.getLevel(),
                bed.getBlockPos(),
                (levelAccessor, pos) -> false
            );
            state.lightCoords = combineResult.apply(new BrightnessCombiner<>()).get(state.lightCoords);
        }
    }

    @Override
    public void submit(BedRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(BedRenderer.modelTransform(state.facing));
        Model.Simple model = state.part == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? this.headModel : this.footModel;
        submitNodeCollector.submitModel(model, Unit.INSTANCE, poseStack, BED_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        poseStack.popPose();
    }
}
