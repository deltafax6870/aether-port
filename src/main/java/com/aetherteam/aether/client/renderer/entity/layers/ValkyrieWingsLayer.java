package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.model.ValkyrieModel;
import com.aetherteam.aether.client.renderer.entity.model.ValkyrieWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.ValkyrieRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ValkyrieWingsLayer<T extends ValkyrieRenderState> extends RenderLayer<T, ValkyrieModel<T>> {
    private final Identifier wingsLocation;
    private final ValkyrieWingsModel<ValkyrieRenderState> wings;

    public ValkyrieWingsLayer(RenderLayerParent<T, ValkyrieModel<T>> entityRenderer, Identifier wingsLocation, ValkyrieWingsModel<ValkyrieRenderState> wingsModel) {
        super(entityRenderer);
        this.wingsLocation = wingsLocation;
        this.wings = wingsModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, T renderState, float yRot, float xRot) {
        this.setupWingRotation(renderState, renderState.ageInTicks);
        if (!renderState.isInvisible) {
            RenderType renderType = RenderTypes.entityCutout(this.wingsLocation, false);
            submitNodeCollector.submitModel(this.wings, renderState, poseStack, renderType, packedLight, OverlayTexture.NO_OVERLAY, renderState.outlineColor, null);
        }
    }

    /**
     * Sets the model rotation of the wings.
     *
     * @param renderState The render state for the entity.
     * @param ticks  The {@link Float} for the entity's age in ticks.
     */
    public void setupWingRotation(T renderState, float ticks) {
        float sinage = this.handleWingSinage(renderState, ticks);
        float targetYRot = Mth.sin(sinage) / 6.0F - 0.2F;
        float targetZRot = Mth.cos(sinage) / (renderState.onGround ? 8.0F : 3.0F) - 0.125F;
        this.wings.leftWing.yRot = targetYRot;
        this.wings.leftWing.zRot = targetZRot;
        this.wings.rightWing.yRot = -targetYRot;
        this.wings.rightWing.zRot = -targetZRot;
    }

    private float handleWingSinage(T renderState, float ticks) {
        return ticks * (renderState.onGround ? 0.15F : 0.65F);
    }
}
