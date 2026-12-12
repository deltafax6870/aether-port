package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.state.SwetRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * [CODE COPY] - {@link net.minecraft.client.renderer.entity.layers.SlimeOuterLayer}.
 */
public class SwetOuterLayer extends RenderLayer<SwetRenderState, SlimeModel> {
    private final SlimeModel outer;
    private final Identifier texture;

    public SwetOuterLayer(RenderLayerParent<SwetRenderState, SlimeModel> entityRenderer, SlimeModel outerModel, Identifier texture) {
        super(entityRenderer);
        this.outer = outerModel;
        this.texture = texture;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SwetRenderState renderState, float yRot, float xRot) {
        boolean flag = renderState.appearsGlowing() && renderState.isInvisible;
        if (!renderState.isInvisible || flag) {
            int overlayCoords = LivingEntityRenderer.getOverlayCoords(renderState, 0.0F);
            if (flag) {
                submitNodeCollector.order(1).submitModel(
                    this.outer,
                    renderState,
                    poseStack,
                    RenderTypes.outline(this.texture),
                    lightCoords,
                    overlayCoords,
                    renderState.outlineColor,
                    null
                );
            } else {
                submitNodeCollector.order(1).submitModel(
                    this.outer,
                    renderState,
                    poseStack,
                    RenderTypes.entityTranslucent(this.texture),
                    lightCoords,
                    overlayCoords,
                    renderState.outlineColor,
                    null
                );
            }
        }
    }
}
