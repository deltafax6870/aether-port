package com.aetherteam.aether.compat.accessories.api.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface AccessoryRenderer {
    <S extends LivingEntityRenderState> void render(ItemStack stack, SlotReference reference, PoseStack matrices, EntityModel<S> model, S renderState, MultiBufferSource buffer, int light, float partialTicks);

    default boolean shouldRenderInFirstPerson(HumanoidArm arm, ItemStack stack, SlotReference reference) {
        return true;
    }

    default <S extends LivingEntityRenderState> void renderOnFirstPerson(HumanoidArm arm, ItemStack stack, SlotReference reference, PoseStack matrices, EntityModel<S> model, S renderState, MultiBufferSource buffer, int light, float partialTicks) {}

    static void followBodyRotations(LivingEntity entity, HumanoidModel<?> model) {}

    static void followBodyRotations(LivingEntity entity, net.minecraft.client.model.Model<?> model) {}

    static void transformToFace(PoseStack matrices, ModelPart part, Side side) {
        part.translateAndRotate(matrices);
    }

    static void transformToModelPart(PoseStack matrices, ModelPart part) {
        part.translateAndRotate(matrices);
    }
}
