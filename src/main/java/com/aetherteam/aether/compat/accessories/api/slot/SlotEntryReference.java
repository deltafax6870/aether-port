package com.aetherteam.aether.compat.accessories.api.slot;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public record SlotEntryReference(SlotReference reference, ItemStack stack) {
    public LivingEntity entity() {
        return this.reference != null ? this.reference.entity() : null;
    }
}