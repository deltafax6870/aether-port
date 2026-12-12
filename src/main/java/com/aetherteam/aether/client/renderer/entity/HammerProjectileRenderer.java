package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.state.HammerRenderState;
import com.aetherteam.aether.entity.projectile.weapon.HammerProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class HammerProjectileRenderer extends EntityRenderer<HammerProjectile, HammerRenderState> {
    public static final Identifier KINGBDOGZ_WAVE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/projectile/kingbdogz_wave.png");
    public static final Identifier JEB_WAVE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/projectile/jeb_wave.png");

    public HammerProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public HammerRenderState createRenderState() {
        return new HammerRenderState();
    }

    @Override
    public void extractRenderState(HammerProjectile entity, HammerRenderState reusedState, float partialTick) {
        super.extractRenderState(entity, reusedState, partialTick);
        reusedState.jeb = entity.getIsJeb();
    }

    /**
     * [VANILLA COPY] - {@link net.minecraft.client.renderer.entity.DragonFireballRenderer}.
     */
    @Override
    public void submit(HammerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(camera.orientation);
        RenderType renderType = RenderTypes.entityCutout(this.getTextureLocation(state));
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            vertex(buffer, pose, state.lightCoords, 0.0F, 0.0F, 0.0F, 1.0F);
            vertex(buffer, pose, state.lightCoords, 1.0F, 0.0F, 1.0F, 1.0F);
            vertex(buffer, pose, state.lightCoords, 1.0F, 1.0F, 1.0F, 0.0F);
            vertex(buffer, pose, state.lightCoords, 0.0F, 1.0F, 0.0F, 0.0F);
        });
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private static void vertex(VertexConsumer builder, PoseStack.Pose pose, int lightCoords, float offsetX, float offsetY, float textureX, float textureY) {
        builder.addVertex(pose, offsetX - 0.5F, offsetY - 0.25F, 0.0F)
            .setColor(-1)
            .setUv(textureX, textureY)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(lightCoords)
            .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    /**
     * Checks whether the projectile should use the Kingbdogz or Jeb hammer texture.
     *
     * @param renderState The {@link HammerRenderState} entity.
     * @return The texture {@link Identifier}.
     */
    public Identifier getTextureLocation(HammerRenderState renderState) {
        return !renderState.jeb ? KINGBDOGZ_WAVE_TEXTURE : JEB_WAVE_TEXTURE;
    }
}
