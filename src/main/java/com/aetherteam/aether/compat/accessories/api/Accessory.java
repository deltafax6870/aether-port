package com.aetherteam.aether.compat.accessories.api;

import com.aetherteam.aether.compat.accessories.api.attributes.AccessoryAttributeBuilder;
import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

public interface Accessory {
    default void tick(ItemStack stack, SlotReference reference) {}

    default void onEquip(ItemStack stack, SlotReference reference) {}

    default void onUnequip(ItemStack stack, SlotReference reference) {}

    default boolean canEquip(ItemStack stack, SlotReference reference) {
        return true;
    }

    default boolean canUnequip(ItemStack stack, SlotReference reference) {
        return true;
    }

    default void getDynamicModifiers(ItemStack stack, SlotReference reference, AccessoryAttributeBuilder builder) {}

    default void getModifiers(ItemStack stack, SlotReference reference, AccessoryAttributeBuilder builder) {}

    default DropRule getDropRule(ItemStack stack, SlotReference reference, DamageSource damageSource) {
        return DropRule.DEFAULT;
    }

    default void onEquipFromUse(ItemStack stack, SlotReference reference) {}

    @Nullable
    default SoundEventData getEquipSound(ItemStack stack, SlotReference reference) {
        return null;
    }

    default boolean canEquipFromUse(ItemStack stack) {
        return true;
    }

    default boolean canEquipFromUse(ItemStack stack, SlotReference reference) {
        return canEquipFromUse(stack);
    }

    default void onBreak(ItemStack stack, SlotReference reference) {}

    default int maxStackSize(ItemStack stack) {
        return 1;
    }

    default void getAttributesTooltip(ItemStack stack, SlotType slotType, List<Component> tooltip) {}

    default void getExtraTooltip(ItemStack stack, List<Component> tooltip) {}
}