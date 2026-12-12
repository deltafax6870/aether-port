package com.aetherteam.aether.client.renderer.accessory;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.item.accessories.miscellaneous.ShieldOfRepulsionItem;
import com.aetherteam.aether.mixin.mixins.client.accessor.PlayerModelAccessor;
import com.aetherteam.nitrogen.ConstantsUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.aetherteam.aether.compat.accessories.api.client.AccessoryRenderer;
import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ShieldOfRepulsionRenderer implements AccessoryRenderer {

    private final HumanoidModel<HumanoidRenderState> shieldModel;
    public final HumanoidModel<HumanoidRenderState> shieldModelArm;

    public ShieldOfRepulsionRenderer() {
        this.shieldModel = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION));
        this.shieldModelArm = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION_ARM));
    }

    /**
     * Renders the Shield of Repulsion overlay over the player's model in third person.
     *
     * @param stack             The {@link ItemStack} for the accessory.
     * @param reference         The {@link SlotReference} for the accessory.
     * @param poseStack         The rendering {@link PoseStack}.
     * @param entityModel       The {@link EntityModel} for the renderer.
     * @param buffer            The rendering {@link MultiBufferSource}.
     * @param packedLight       The {@link Integer} for the packed lighting for rendering.
     * @param partialTicks      The {@link Float} for the game's partial ticks.
     */
    @Override
    public <S extends LivingEntityRenderState> void render(ItemStack stack, SlotReference reference, PoseStack poseStack, EntityModel<S> entityModel, S renderState, MultiBufferSource buffer, int packedLight, float partialTicks) {
        LivingEntity livingEntity = reference.entity();
        ShieldOfRepulsionItem shield = (ShieldOfRepulsionItem) stack.getItem();
        Identifier texture;
        HumanoidModel<HumanoidRenderState> model;

        if (livingEntity instanceof Player player && entityModel instanceof PlayerModel playerModel) {
            PlayerModelAccessor playerModelAccessor = (PlayerModelAccessor) playerModel;
            var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
            Vec3 motion = player.getDeltaMovement();
            model = this.shieldModel;
            if (!data.isMoving() || (data.isMoving() && motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0)) {
                texture = playerModelAccessor.aether$getSlim() ? shield.getShieldOfRepulsionSlimTexture() : shield.getShieldOfRepulsionTexture();
            } else {
                texture = playerModelAccessor.aether$getSlim() ? shield.getShieldOfRepulsionSlimInactiveTexture() : shield.getShieldOfRepulsionInactiveTexture();
            }
        } else {
            model = this.shieldModel;
            Vec3 motion = livingEntity.getDeltaMovement();
            if (motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0) {
                texture = shield.getShieldOfRepulsionTexture();
            } else {
                texture = shield.getShieldOfRepulsionInactiveTexture();
            }
        }

        AccessoryRenderer.followBodyRotations(reference.entity(), model);
        VertexConsumer consumer = buffer.getBuffer(shieldOfRepulsionRenderType(texture));
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
    }

    @Override
    public boolean shouldRenderInFirstPerson(HumanoidArm arm, ItemStack stack, SlotReference reference) {
        return !(reference.entity() instanceof Player player) || !player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak();
    }

    @Override
    public <S extends LivingEntityRenderState> void renderOnFirstPerson(HumanoidArm arm, ItemStack stack, SlotReference reference, PoseStack matrices, EntityModel<S> model, S renderState, MultiBufferSource multiBufferSource, int light, float partialTicks) {
        LivingEntity livingEntity = reference.entity();
        if (livingEntity instanceof AbstractClientPlayer player && renderState instanceof HumanoidRenderState humanoidRenderState) {
            this.renderFirstPerson(stack, matrices, multiBufferSource, light, player, humanoidRenderState, arm);
        }
    }

    /**
     * Renders the Shield of Repulsion overlay over the player's hands in first person.
     * This also renders a dummy model of the player's hand to get around an issue with transparency culling
     * normally making the player's hand invisible.
     *
     * @param stack       The {@link ItemStack} for the accessory.
     * @param poseStack   The rendering {@link PoseStack}.
     * @param buffer      The rendering {@link MultiBufferSource}.
     * @param packedLight The {@link Integer} for the packed lighting for rendering.
     * @param player      The {@link AbstractClientPlayer} to render for.
     * @param arm         The {@link HumanoidArm} to render on.
     */
    public void renderFirstPerson(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, HumanoidRenderState renderState, HumanoidArm arm) {
        boolean isSlim = player.getSkin().model() == PlayerModelType.SLIM;
        this.setupShieldOnHand(stack, this.shieldModelArm, poseStack, buffer, packedLight, player, renderState, arm, isSlim);
    }

    /**
     * Handles rendering the shield overlay model over the player's hands.
     *
     * @param stack       The {@link ItemStack} for the accessory.
     * @param model       The player's {@link HumanoidModel}.
     * @param poseStack   The rendering {@link PoseStack}.
     * @param buffer      The rendering {@link MultiBufferSource}.
     * @param packedLight The {@link Integer} for the packed lighting for rendering.
     * @param player      The {@link AbstractClientPlayer} to render for.
     * @param arm         The {@link HumanoidArm} to render on.
     * @param isSlim      Whether the arm model is slim, as a {@link Boolean}.
     */
    private void setupShieldOnHand(ItemStack stack, HumanoidModel<HumanoidRenderState> model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, HumanoidRenderState renderState, HumanoidArm arm, boolean isSlim) {
        this.setupModel(model, renderState);

        Identifier texture;
        ShieldOfRepulsionItem shield = (ShieldOfRepulsionItem) stack.getItem();

        var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
        Vec3 motion = player.getDeltaMovement();
        if (!data.isMoving() || (data.isMoving() && motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0)) {
            texture = shield.getShieldOfRepulsionTexture();
        } else {
            texture = shield.getShieldOfRepulsionInactiveTexture();
        }

        VertexConsumer consumer = buffer.getBuffer(RenderTypes.entityTranslucent(texture, false));

        boolean flag = arm != HumanoidArm.LEFT;
        float f = flag ? 1.0F : -1.0F;
        float offset = isSlim ? 0.0425F : 0.0F;
        poseStack.translate((f * offset) - 0.0025, 0.0025, -0.0025);

        if (arm == HumanoidArm.RIGHT) {
            this.renderShieldOnHand(model.rightArm, poseStack, packedLight, consumer);
        } else if (arm == HumanoidArm.LEFT) {
            this.renderShieldOnHand(model.leftArm, poseStack, packedLight, consumer);
        }
    }

    /**
     * Applies basic model properties for an arm model.
     *
     * @param model  The player's {@link PlayerModel}.
     * @param renderState The {@link AbstractClientPlayer} to render for.
     */
    private void setupModel(HumanoidModel<HumanoidRenderState> model, HumanoidRenderState renderState) {
        model.head.visible = false;
        model.hat.visible = false;
        model.body.visible = false;
        model.rightArm.visible = false;
        model.leftArm.visible = false;
        model.rightLeg.visible = false;
        model.leftLeg.visible = false;
        renderState.attackTime = 0.0F;
        renderState.isCrouching = false;
        renderState.swimAmount = 0.0F;
        model.setupAnim(renderState);
    }

    /**
     * Renders the shield overlay model on a player's hand.
     *
     * @param shieldArm   The {@link ModelPart} for the arm.
     * @param poseStack   The rendering {@link PoseStack}.
     * @param packedLight The {@link Integer} for the packed lighting for rendering.
     * @param consumer    The {@link VertexConsumer} for rendering.
     */
    private void renderShieldOnHand(ModelPart shieldArm, PoseStack poseStack, int packedLight, VertexConsumer consumer) {
        shieldArm.visible = true;
        shieldArm.xRot = 0.0F;
        shieldArm.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
    }

    public static RenderType shieldOfRepulsionRenderType(Identifier location) {
        return RenderTypes.entityTranslucent(location, false);
    }
}
