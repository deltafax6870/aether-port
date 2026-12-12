package com.aetherteam.aether.compat.accessories.api;

import com.aetherteam.aether.compat.accessories.api.slot.SlotEntryReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class AccessoriesAPI {
    public static Optional<SlotEntryReference> getFirstEquipped(LivingEntity entity, Predicate<ItemStack> predicate) {
        AccessoriesCapability cap = AccessoriesCapability.get(entity);
        return cap != null ? Optional.ofNullable(cap.getFirstEquipped(predicate)) : Optional.empty();
    }

    public static List<SlotEntryReference> getEquipped(LivingEntity entity, Item item) {
        AccessoriesCapability cap = AccessoriesCapability.get(entity);
        return cap != null ? cap.getEquipped(item) : List.of();
    }
}