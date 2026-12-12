package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.model.HaloModel;
import com.aetherteam.aether.client.renderer.entity.state.PhygRenderState;
import com.aetherteam.aether.mixin.mixins.client.accessor.QuadrupedModelAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class PhygHaloLayer extends RenderLayer<PhygRenderState, PigModel> {
    private static final Identifier HALO_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/perks/halo.png");
    private final HaloModel<PhygRenderState> phygHalo;

    public PhygHaloLayer(RenderLayerParent<PhygRenderState, PigModel> entityRenderer, HaloModel<PhygRenderState> haloModel) {
        super(entityRenderer);
        this.phygHalo = haloModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, PhygRenderState renderState, float yRot, float xRot) {
        if (renderState.nameTag != null && renderState.nameTag.getString().equals("KingPhygieBoo")) {
            QuadrupedModelAccessor quadrupedModelAccessor = (QuadrupedModelAccessor) this.getParentModel();
            this.phygHalo.halo.yRot = quadrupedModelAccessor.aether$getHead().yRot;
            this.phygHalo.halo.xRot = quadrupedModelAccessor.aether$getHead().xRot;
            this.phygHalo.setupAnim(renderState);
            submitNodeCollector.order(1).submitModel(
                this.phygHalo,
                renderState,
                poseStack,
                RenderTypes.eyes(HALO_LOCATION),
                lightCoords,
                OverlayTexture.NO_OVERLAY,
                renderState.outlineColor,
                null
            );
        }
    }
}
