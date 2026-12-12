package com.aetherteam.aether.client.renderer.blockentity;

import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.block.dungeon.ChestMimicBlock;
import com.aetherteam.aether.blockentity.ChestMimicBlockEntity;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import com.aetherteam.aether.integration.lootr.LootrCompat;

import java.util.Calendar;

public class ChestMimicRenderer implements BlockEntityRenderer<ChestMimicBlockEntity, ChestRenderState> {
    private static final SpriteId LOOTR_MATERIAL = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath("lootr", "entity/chest/normal"));
    private final ChestModel model;
    private final SpriteGetter sprites;
    private boolean xmasTextures = false;

    public ChestMimicRenderer(BlockEntityRendererProvider.Context context) {
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(Calendar.MONTH) + 1 == 12 && calendar.get(Calendar.DATE) >= 24 && calendar.get(Calendar.DATE) <= 26) {
            this.xmasTextures = true;
        }
        this.model = new ChestModel(context.bakeLayer(AetherModelLayers.CHEST_MIMIC));
        this.sprites = context.sprites();
    }

    @Override
    public ChestRenderState createRenderState() {
        return new ChestRenderState();
    }

    @Override
    public void extractRenderState(ChestMimicBlockEntity blockEntity, ChestRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(blockEntity, state, crumblingOverlay);
        BlockState blockState = blockEntity.getLevel() != null ? blockEntity.getBlockState() : AetherBlocks.CHEST_MIMIC.get().defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        state.facing = blockState.getBlock() instanceof ChestMimicBlock ? blockState.getValue(ChestBlock.FACING) : Direction.SOUTH;
        state.type = ChestType.SINGLE;
        state.open = 0.0F;
        state.material = this.xmasTextures ? ChestRenderState.ChestMaterialType.CHRISTMAS : ChestRenderState.ChestMaterialType.REGULAR;
    }

    @Override
    public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));
        SpriteId spriteId = getSprite(state);
        submitNodeCollector.submitModel(
                this.model,
                0.0F,
                poseStack,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                -1,
                spriteId,
                this.sprites,
                0,
                state.breakProgress
        );
        poseStack.popPose();
    }

    private SpriteId getSprite(ChestRenderState state) {
        if (LootrCompat.shouldUseLootrTextures()) {
            return LOOTR_MATERIAL;
        }
        return Sheets.chooseSprite(state.material, state.type);
    }
}
