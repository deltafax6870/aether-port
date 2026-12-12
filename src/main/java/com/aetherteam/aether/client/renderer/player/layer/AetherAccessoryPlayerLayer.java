package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.attachment.AetherAccessoryAttachment;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.AetherRenderStateModifiers;
import com.aetherteam.aether.client.renderer.accessory.model.GlovesModel;
import com.aetherteam.aether.client.renderer.accessory.model.PendantModel;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.aetherteam.aether.item.accessories.miscellaneous.ShieldOfRepulsionItem;
import com.aetherteam.aether.item.accessories.pendant.PendantItem;
import com.aetherteam.aether.mixin.mixins.client.accessor.PlayerModelAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public class AetherAccessoryPlayerLayer<T extends AvatarRenderState, M extends PlayerModel> extends RenderLayer<T, M> {
    private final GlovesModel glovesModel;
    private final GlovesModel glovesModelSlim;
    private final GlovesModel glovesTrimModel;
    private final GlovesModel glovesTrimModelSlim;
    private final PendantModel pendantModel;
    private final HumanoidModel<HumanoidRenderState> shieldModel;
    private final HumanoidModel<HumanoidRenderState> shieldModelSlim;

    public AetherAccessoryPlayerLayer(RenderLayerParent<T, M> entityRenderer, EntityModelSet modelSet) {
        super(entityRenderer);
        this.glovesModel = new GlovesModel(modelSet.bakeLayer(AetherModelLayers.GLOVES));
        this.glovesModelSlim = new GlovesModel(modelSet.bakeLayer(AetherModelLayers.GLOVES_SLIM));
        this.glovesTrimModel = new GlovesModel(modelSet.bakeLayer(AetherModelLayers.GLOVES_TRIM));
        this.glovesTrimModelSlim = new GlovesModel(modelSet.bakeLayer(AetherModelLayers.GLOVES_TRIM_SLIM));
        this.pendantModel = new PendantModel(modelSet.bakeLayer(AetherModelLayers.PENDANT));
        this.shieldModel = new HumanoidModel<>(modelSet.bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION));
        this.shieldModelSlim = new HumanoidModel<>(modelSet.bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION_SLIM));
    }

    private static void copyModelPart(net.minecraft.client.model.geom.ModelPart to, net.minecraft.client.model.geom.ModelPart from) {
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.xRot = from.xRot;
        to.yRot = from.yRot;
        to.zRot = from.zRot;
        to.xScale = from.xScale;
        to.yScale = from.yScale;
        to.zScale = from.zScale;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, T renderState, float netHeadYaw, float headPitch) {
        if (renderState.isInvisible || Boolean.TRUE.equals(renderState.getRenderData(AetherRenderStateModifiers.HAS_INVISIBILITY_CLOAK))) return;

        UUID playerUUID = renderState.getRenderData(AetherRenderStateModifiers.UUID);
        Player player = null;
        if (Minecraft.getInstance().level != null && playerUUID != null) {
            player = Minecraft.getInstance().level.getPlayerByUUID(playerUUID);
        }
        if (player == null) {
            player = Minecraft.getInstance().player;
        }
        if (player == null || !player.hasData(AetherDataAttachments.AETHER_ACCESSORIES)) return;

        AetherAccessoryAttachment attachment = player.getData(AetherDataAttachments.AETHER_ACCESSORIES);
        M parentModel = this.getParentModel();
        boolean isSlim = parentModel instanceof PlayerModelAccessor accessor && accessor.aether$getSlim();

        // 1. Gloves
        ItemStack glovesStack = attachment.getItem(AetherAccessoryAttachment.GLOVES_SLOT);
        if (!glovesStack.isEmpty() && glovesStack.getItem() instanceof GlovesItem glovesItem) {
            GlovesModel gModel = isSlim ? this.glovesModelSlim : this.glovesModel;
            gModel.setupAnim((HumanoidRenderState) renderState);
            copyModelPart(gModel.rightArm, parentModel.rightArm);
            copyModelPart(gModel.leftArm, parentModel.leftArm);

            int color = -1;
            if (glovesStack.has(DataComponents.DYED_COLOR)) {
                color = 0xFF000000 | glovesStack.get(DataComponents.DYED_COLOR).rgb();
            }
            Identifier texture = glovesItem.getGlovesTexture();
            RenderType renderType = RenderTypes.entityCutout(texture);
            submitNodeCollector.order(1).submitModel(
                gModel,
                renderState,
                poseStack,
                renderType,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                color,
                null,
                renderState.outlineColor,
                null
            );

            if (glovesStack.hasFoil()) {
                submitNodeCollector.order(2).submitModel(
                    gModel,
                    renderState,
                    poseStack,
                    RenderTypes.entityGlint(),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    -1,
                    null,
                    renderState.outlineColor,
                    null
                );
            }
        }

        // 2. Pendant
        ItemStack pendantStack = attachment.getItem(AetherAccessoryAttachment.PENDANT_SLOT);
        if (!pendantStack.isEmpty() && pendantStack.getItem() instanceof PendantItem pendantItem) {
            this.pendantModel.setupAnim((HumanoidRenderState) renderState);
            copyModelPart(this.pendantModel.body, parentModel.body);

            Identifier texture = pendantItem.getPendantTexture();
            RenderType renderType = RenderTypes.entityCutout(texture);
            submitNodeCollector.order(1).submitModel(
                this.pendantModel,
                renderState,
                poseStack,
                renderType,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                renderState.outlineColor,
                null
            );

            if (pendantStack.hasFoil()) {
                submitNodeCollector.order(2).submitModel(
                    this.pendantModel,
                    renderState,
                    poseStack,
                    RenderTypes.entityGlint(),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    -1,
                    null,
                    renderState.outlineColor,
                    null
                );
            }
        }

        // 3. Shield of Repulsion
        ItemStack shieldStack = attachment.getItem(AetherAccessoryAttachment.SHIELD_SLOT);
        if (!shieldStack.isEmpty() && shieldStack.getItem() instanceof ShieldOfRepulsionItem shieldItem) {
            HumanoidModel<HumanoidRenderState> sModel = isSlim ? this.shieldModelSlim : this.shieldModel;
            sModel.setupAnim((HumanoidRenderState) renderState);
            sModel.root().visible = true;
            copyModelPart(sModel.head, parentModel.head);
            copyModelPart(sModel.hat, parentModel.hat);
            copyModelPart(sModel.body, parentModel.body);
            copyModelPart(sModel.rightArm, parentModel.rightArm);
            copyModelPart(sModel.leftArm, parentModel.leftArm);
            copyModelPart(sModel.rightLeg, parentModel.rightLeg);
            copyModelPart(sModel.leftLeg, parentModel.leftLeg);

            var aetherData = player.getData(AetherDataAttachments.AETHER_PLAYER);
            var motion = player.getDeltaMovement();
            boolean isMoving = aetherData.isMoving() && (motion.x() != 0.0 || motion.z() != 0.0);
            Identifier texture;
            if (!isMoving) {
                texture = isSlim ? shieldItem.getShieldOfRepulsionSlimTexture() : shieldItem.getShieldOfRepulsionTexture();
            } else {
                texture = isSlim ? shieldItem.getShieldOfRepulsionSlimInactiveTexture() : shieldItem.getShieldOfRepulsionInactiveTexture();
            }
            submitNodeCollector.order(1).submitModel(
                sModel,
                renderState,
                poseStack,
                RenderTypes.entityTranslucent(texture, false),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                renderState.outlineColor,
                null
            );
        }
    }
}
