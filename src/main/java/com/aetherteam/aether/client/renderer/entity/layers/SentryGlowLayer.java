package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.state.SentryRenderState;
import com.aetherteam.aether.entity.monster.dungeon.Sentry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SentryGlowLayer<T extends SentryRenderState, M extends EntityModel<EntityRenderState>> extends RenderLayer<T, M> {
    private static final RenderType SENTRY_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sentry/eye.png"));

    public SentryGlowLayer(RenderLayerParent<T, M> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, T renderState, float yRot, float xRot) {
        if (renderState.awake) {
            submitNodeCollector.order(1)
                .submitModel(this.getParentModel(), renderState, poseStack, this.renderType(), packedLight, OverlayTexture.NO_OVERLAY, renderState.outlineColor, null);
        }
    }

    public RenderType renderType() {
        return SENTRY_EYE;
    }
}
