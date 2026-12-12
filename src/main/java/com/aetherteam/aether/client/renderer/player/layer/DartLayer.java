package com.aetherteam.aether.client.renderer.player.layer;

import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

public class DartLayer<M extends PlayerModel> extends StuckInBodyLayer<M, ArrowRenderState> {
    private final ContextKey<Integer> dartCount;

    public DartLayer(LivingEntityRenderer<?, AvatarRenderState, M> renderer, EntityModelSet modelSet, ContextKey<Integer> dartCount, Identifier texture, float offset) {
        super(renderer, new ArrowModel(modelSet.bakeLayer(ModelLayers.ARROW)), new ArrowRenderState(), texture, PlacementStyle.IN_CUBE);
        this.dartCount = dartCount;
    }

    @Override
    protected int numStuck(AvatarRenderState renderState) {
        return renderState.getRenderDataOrDefault(this.dartCount, 0);
    }
}
