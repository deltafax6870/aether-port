package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.WingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class QuadrupedWingsLayer<T extends WingEntityRenderState, M extends QuadrupedModel<LivingEntityRenderState>> extends RenderLayer<T, M> {
    private final Identifier resourceLocation;
    private final QuadrupedWingsModel<T> wings;

    public QuadrupedWingsLayer(RenderLayerParent<T, M> entityRenderer, QuadrupedWingsModel<T> wingsModel, Identifier resourceLocation) {
        super(entityRenderer);
        this.wings = wingsModel;
        this.resourceLocation = resourceLocation;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, T renderState, float yRot, float xRot) {
        if (!renderState.isInvisible) {
            poseStack.pushPose();
            if (renderState.isBaby) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
                poseStack.translate(0.0F, 1.5F, 0.0F);
            }
            this.wings.setupAnim(renderState);
            submitNodeCollector.submitModel(
                this.wings,
                renderState,
                poseStack,
                RenderTypes.entityCutout(this.resourceLocation),
                lightCoords,
                LivingEntityRenderer.getOverlayCoords(renderState, 0.0F),
                renderState.outlineColor,
                null
            );
            poseStack.popPose();
        }
    }
}
