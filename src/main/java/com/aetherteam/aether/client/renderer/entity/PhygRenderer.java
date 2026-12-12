package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.AetherSaddleLayer;
import com.aetherteam.aether.client.renderer.entity.layers.PhygHaloLayer;
import com.aetherteam.aether.client.renderer.entity.layers.QuadrupedWingsLayer;
import com.aetherteam.aether.client.renderer.entity.model.HaloModel;
import com.aetherteam.aether.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.PhygRenderState;
import com.aetherteam.aether.entity.passive.Phyg;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;

public class PhygRenderer extends AgeableMobRenderer<Phyg, PhygRenderState, PigModel> {
    private static final Identifier PHYG_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/phyg/phyg.png");
    private static final Identifier PHYG_WINGS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/phyg/phyg_wings.png");
    private static final Identifier PHYG_SADDLE_TEXTURE = Identifier.withDefaultNamespace("textures/entity/pig/pig_saddle.png");

    public PhygRenderer(EntityRendererProvider.Context context) {
        super(context, new PigModel(context.bakeLayer(AetherModelLayers.PHYG)), new PigModel(context.bakeLayer(AetherModelLayers.PHYG_BABY)), 0.7F);
        this.addLayer(new QuadrupedWingsLayer<>(this, new QuadrupedWingsModel<>(context.bakeLayer(AetherModelLayers.PHYG_WINGS)), PHYG_WINGS_TEXTURE));
        this.addLayer(new AetherSaddleLayer<>(this, new PigModel(context.bakeLayer(AetherModelLayers.PHYG_SADDLE)), new PigModel(context.bakeLayer(AetherModelLayers.PHYG_BABY_SADDLE)), PHYG_SADDLE_TEXTURE, PhygRenderState::isSaddled));
        this.addLayer(new PhygHaloLayer(this, new HaloModel<>(context.bakeLayer(AetherModelLayers.PHYG_HALO))));
    }

    @Override
    public PhygRenderState createRenderState() {
        return new PhygRenderState();
    }

    @Override
    public void extractRenderState(Phyg phyg, PhygRenderState reusedState, float partialTick) {
        super.extractRenderState(phyg, reusedState, partialTick);
        float aimingForFold = phyg.onGround() ? 0.1F : 1.0F;
        phyg.setWingFold(phyg.getWingFold() + (aimingForFold - phyg.getWingFold()) / 37.5F);
        reusedState.wingAngle = (phyg.getWingFold() * Mth.sin(reusedState.ageInTicks / 15.9F));
        reusedState.wingHold = phyg.getWingFold();
        reusedState.saddle = phyg.getItemBySlot(EquipmentSlot.SADDLE).copy();
    }

    @Override
    public Identifier getTextureLocation(PhygRenderState renderState) {
        return PHYG_TEXTURE;
    }
}
