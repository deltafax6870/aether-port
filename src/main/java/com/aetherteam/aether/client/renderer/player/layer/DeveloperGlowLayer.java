package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.client.renderer.AetherRenderStateModifiers;
import com.aetherteam.aether.perk.PerkUtil;
import com.aetherteam.aether.perk.data.ClientDeveloperGlowPerkData;
import com.aetherteam.aether.perk.types.DeveloperGlow;
import com.aetherteam.nitrogen.api.users.User;
import com.aetherteam.nitrogen.api.users.UserData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.apache.commons.lang3.tuple.Triple;

import java.awt.Color;
import java.util.Map;
import java.util.UUID;

public class DeveloperGlowLayer<T extends AvatarRenderState, M extends PlayerModel> extends RenderLayer<T, M> {
    public DeveloperGlowLayer(RenderLayerParent<T, M> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, T entity, float netHeadYaw, float headPitch) {
        if (!entity.isInvisible) {
            User user = UserData.Client.getClientUser();
            UUID playerUUID = entity.getRenderData(AetherRenderStateModifiers.UUID);
            Map<UUID, DeveloperGlow> developerGlows = ClientDeveloperGlowPerkData.INSTANCE.getClientPerkData();
            if (playerUUID != null && (Minecraft.getInstance().screen instanceof AetherCustomizationsScreen aetherCustomizationsScreen && aetherCustomizationsScreen.developerGlowEnabled && Minecraft.getInstance().player != null && playerUUID.equals(Minecraft.getInstance().player.getUUID()) && user != null && PerkUtil.hasDeveloperGlow().test(user))
                    || (!(Minecraft.getInstance().screen instanceof AetherCustomizationsScreen) && developerGlows.containsKey(playerUUID))) {
                Triple<Float, Float, Float> color;
                if (Minecraft.getInstance().screen instanceof AetherCustomizationsScreen aetherCustomizationsScreen) {
                    color = PerkUtil.getPerkColor(aetherCustomizationsScreen.developerGlowColor);
                } else {
                    color = PerkUtil.getPerkColor(developerGlows.get(playerUUID).hexColor());
                }
                int tint = color != null ? new Color(color.getLeft(), color.getMiddle(), color.getRight(), 1.0F).getRGB() : -1;
                submitNodeCollector.order(1).submitModel(
                        this.getParentModel(),
                        entity,
                        poseStack,
                        RenderTypes.eyes(entity.skin.body().texturePath()),
                        15728640,
                        OverlayTexture.NO_OVERLAY,
                        tint,
                        null
                );
            }
        }
    }
}
