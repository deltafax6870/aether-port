package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.AetherRenderStateModifiers;
import com.aetherteam.aether.client.renderer.entity.model.HaloModel;
import com.aetherteam.aether.perk.PerkUtil;
import com.aetherteam.aether.perk.data.ClientHaloPerkData;
import com.aetherteam.aether.perk.types.Halo;
import com.aetherteam.nitrogen.api.users.User;
import com.aetherteam.nitrogen.api.users.UserData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.tuple.Triple;

import java.awt.Color;
import java.util.Map;
import java.util.UUID;

public class PlayerHaloLayer<T extends AvatarRenderState, M extends PlayerModel> extends RenderLayer<T, M> {
    private static final Identifier PLAYER_HALO_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/perks/halo.png");
    private static final Identifier PLAYER_HALO_GRAYSCALE_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/perks/halo_grayscale.png");
    private final HaloModel<AvatarRenderState> playerHalo;

    public PlayerHaloLayer(RenderLayerParent<T, M> entityRenderer, EntityModelSet modelSet) {
        super(entityRenderer);
        this.playerHalo = new HaloModel<>(modelSet.bakeLayer(AetherModelLayers.PLAYER_HALO));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, T entity, float netHeadYaw, float headPitch) {
        if (!entity.isInvisible) {
            User user = UserData.Client.getClientUser();
            UUID playerUUID = entity.getRenderData(AetherRenderStateModifiers.UUID);
            Map<UUID, Halo> halos = ClientHaloPerkData.INSTANCE.getClientPerkData();
            if (playerUUID != null && (Minecraft.getInstance().screen instanceof AetherCustomizationsScreen aetherCustomizationsScreen && aetherCustomizationsScreen.haloEnabled && Minecraft.getInstance().player != null && playerUUID.equals(Minecraft.getInstance().player.getUUID()) && user != null && PerkUtil.hasHalo().test(user))
                || (!(Minecraft.getInstance().screen instanceof AetherCustomizationsScreen) && halos.containsKey(playerUUID))) {
                this.playerHalo.halo.yRot = this.getParentModel().head.yRot;
                this.playerHalo.halo.xRot = this.getParentModel().head.xRot;
                if (entity.isCrouching) {
                    this.playerHalo.halo.y = 4.2F;
                } else {
                    this.playerHalo.halo.y = 0.0F;
                }
                Triple<Float, Float, Float> color;
                if (Minecraft.getInstance().screen instanceof AetherCustomizationsScreen aetherCustomizationsScreen) {
                    color = PerkUtil.getPerkColor(aetherCustomizationsScreen.haloColor);
                } else {
                    color = PerkUtil.getPerkColor(halos.get(playerUUID).hexColor());
                }
                int tint = color != null ? new Color(color.getLeft(), color.getMiddle(), color.getRight(), 1.0F).getRGB() : -1;
                Identifier texture = color != null ? PLAYER_HALO_GRAYSCALE_LOCATION : PLAYER_HALO_LOCATION;
                submitNodeCollector.order(1).submitModel(this.playerHalo, entity, poseStack, RenderTypes.entityTranslucent(texture, false), packedLight, OverlayTexture.NO_OVERLAY, tint, null, entity.outlineColor, null);
            }
        }
    }
}
