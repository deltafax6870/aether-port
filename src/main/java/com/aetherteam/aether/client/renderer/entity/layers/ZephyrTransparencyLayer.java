package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.model.ZephyrModel;
import com.aetherteam.aether.client.renderer.entity.state.ZephyrRenderState;
import com.aetherteam.aether.entity.monster.Zephyr;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class ZephyrTransparencyLayer extends RenderLayer<ZephyrRenderState, EntityModel<ZephyrRenderState>> {
    private static final Identifier ZEPHYR_TRANSPARENCY_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/zephyr/zephyr_layer.png");
    private final ZephyrModel transparency;

    public ZephyrTransparencyLayer(RenderLayerParent<ZephyrRenderState, EntityModel<ZephyrRenderState>> entityRenderer, ZephyrModel transparencyModel) {
        super(entityRenderer);
        this.transparency = transparencyModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, ZephyrRenderState renderState, float yRot, float xRot) {
        if (this.getParentModel() instanceof ZephyrModel && !renderState.isInvisible) {
            this.transparency.setupAnim(renderState);
            RenderType renderType = RenderTypes.entityTranslucent(ZEPHYR_TRANSPARENCY_TEXTURE);
            submitNodeCollector.submitModel(this.transparency, renderState, poseStack, renderType, packedLight, OverlayTexture.NO_OVERLAY, renderState.outlineColor, null);
        }
    }
}
