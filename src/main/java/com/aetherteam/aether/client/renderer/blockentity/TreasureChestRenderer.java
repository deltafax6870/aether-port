package com.aetherteam.aether.client.renderer.blockentity;

import com.aetherteam.aether.blockentity.TreasureChestBlockEntity;
import com.aetherteam.aether.client.AetherAtlases;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;

public class TreasureChestRenderer extends ChestRenderer<TreasureChestBlockEntity> {
    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;

    public TreasureChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.sprites = context.sprites();
        this.models = LAYERS.map(context::bakeLayer).map(ChestModel::new);
    }

    @Override
    public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.mulPose(modelTransformation(state.facing));
        float f = state.open;
        f = 1.0F - f;
        f = 1.0F - f * f * f;
        SpriteId spriteId = switch (state.type) {
            case LEFT -> AetherAtlases.TREASURE_CHEST_LEFT_MATERIAL;
            case RIGHT -> AetherAtlases.TREASURE_CHEST_RIGHT_MATERIAL;
            case SINGLE -> AetherAtlases.TREASURE_CHEST_MATERIAL;
        };
        ChestModel chestModel = this.models.select(state.type);
        submitNodeCollector.submitModel(chestModel, f, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, spriteId, this.sprites, 0, state.breakProgress);
        poseStack.popPose();
    }
}
