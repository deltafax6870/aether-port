package com.aetherteam.aether.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.util.function.Predicate;

public class AetherSaddleLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final Identifier textureLocation;
    private final EntityModel<? super S> adultModel;
    private final EntityModel<? super S> babyModel;
    private final Predicate<S> isSaddled;

    public AetherSaddleLayer(RenderLayerParent<S, M> renderer, EntityModel<? super S> adultModel, EntityModel<? super S> babyModel, Identifier textureLocation, Predicate<S> isSaddled) {
        super(renderer);
        this.adultModel = adultModel;
        this.babyModel = babyModel;
        this.textureLocation = textureLocation;
        this.isSaddled = isSaddled;
    }

    public AetherSaddleLayer(RenderLayerParent<S, M> renderer, EntityModel<? super S> model, Identifier textureLocation, Predicate<S> isSaddled) {
        this(renderer, model, model, textureLocation, isSaddled);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (this.isSaddled.test(state)) {
            EntityModel<? super S> model = state.isBaby ? this.babyModel : this.adultModel;
            submitNodeCollector.submitModel(
                model,
                state,
                poseStack,
                RenderTypes.entityCutout(this.textureLocation),
                lightCoords,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                state.outlineColor,
                null
            );
        }
    }
}
