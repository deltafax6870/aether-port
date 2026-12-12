package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.attachment.AetherAccessoryAttachment;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.accessory.model.GlovesModel;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.aetherteam.aether.mixin.mixins.client.accessor.PlayerModelAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Unique
    private static EntityModelSet aether$lastModelSet;
    @Unique
    private static GlovesModel aether$glovesFirstPerson;

    @Unique
    private static GlovesModel aether$getGlovesFirstPerson() {
        EntityModelSet current = Minecraft.getInstance().getEntityModels();
        if (aether$lastModelSet != current || aether$glovesFirstPerson == null) {
            aether$lastModelSet = current;
            aether$glovesFirstPerson = new GlovesModel(current.bakeLayer(AetherModelLayers.GLOVES_FIRST_PERSON));
        }
        return aether$glovesFirstPerson;
    }

    @Inject(method = "renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V", at = @At("TAIL"))
    private void aether$renderHandGloves(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, Identifier skinTexture, ModelPart armPart, boolean hasSleeve, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.hasData(AetherDataAttachments.AETHER_ACCESSORIES)) {
            return;
        }
        if (player.isInvisible()) {
            return;
        }
        if (player.hasData(AetherDataAttachments.AETHER_PLAYER) && player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak()) {
            return;
        }

        AetherAccessoryAttachment attachment = player.getData(AetherDataAttachments.AETHER_ACCESSORIES);
        ItemStack glovesStack = attachment.getItem(AetherAccessoryAttachment.GLOVES_SLOT);
        if (glovesStack.isEmpty() || !(glovesStack.getItem() instanceof GlovesItem glovesItem)) {
            return;
        }

        AvatarRenderer<?> self = (AvatarRenderer<?>) (Object) this;
        PlayerModel playerModel = (PlayerModel) (Object) self.getModel();
        boolean isRightHand = (armPart == playerModel.rightArm);
        boolean isSlim = playerModel instanceof PlayerModelAccessor accessor && accessor.aether$getSlim();
        GlovesModel gModel = aether$getGlovesFirstPerson();

        ModelPart gloveArm = isRightHand ? gModel.rightArm : gModel.leftArm;

        gModel.head.visible = false;
        gModel.hat.visible = false;
        gModel.body.visible = false;
        gModel.rightLeg.visible = false;
        gModel.leftLeg.visible = false;
        gModel.rightArm.visible = isRightHand;
        gModel.leftArm.visible = !isRightHand;

        gloveArm.loadPose(armPart.storePose());
        gloveArm.xScale = armPart.xScale;
        gloveArm.yScale = armPart.yScale;
        gloveArm.zScale = armPart.zScale;
        gloveArm.visible = true;

        int color = -1;
        if (glovesStack.has(DataComponents.DYED_COLOR)) {
            color = 0xFF000000 | glovesStack.get(DataComponents.DYED_COLOR).rgb();
        }
        Identifier texture = glovesItem.getGlovesTexture();

        poseStack.pushPose();
        float f = isRightHand ? 1.0F : -1.0F;
        float offset = isSlim ? 0.0425F : 0.0F;
        poseStack.translate((f * offset) - 0.0025F, 0.0025F, -0.0025F);
        poseStack.scale(1.002F, 1.002F, 1.002F);

        submitNodeCollector.order(2).submitModelPart(
            gloveArm,
            poseStack,
            RenderTypes.entityCutout(texture),
            lightCoords,
            OverlayTexture.NO_OVERLAY,
            null,
            false,
            false,
            color,
            null,
            0
        );

        if (glovesStack.hasFoil()) {
            submitNodeCollector.order(3).submitModelPart(
                gloveArm,
                poseStack,
                RenderTypes.entityGlint(),
                lightCoords,
                OverlayTexture.NO_OVERLAY,
                null,
                false,
                false,
                -1,
                null,
                0
            );
        }

        poseStack.popPose();
    }
}
