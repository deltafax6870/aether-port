package com.aetherteam.aether.compat.accessories.api;

import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class AccessoryRegistry {
    private static final Map<Item, Accessory> ACCESSORIES = new HashMap<>();
    private static final Accessory DEFAULT = new Accessory() {};

    public static void register(Item item, Accessory accessory) {
        ACCESSORIES.put(item, accessory);
    }

    public static boolean isAccessory(ItemStack stack) {
        return isAccessory(stack.getItem());
    }

    public static boolean isAccessory(Item item) {
        return item instanceof Accessory || ACCESSORIES.containsKey(item);
    }

    public static Accessory getAccessoryOrDefault(ItemStack stack) {
        return getAccessoryOrDefault(stack.getItem());
    }

    public static Accessory getAccessoryOrDefault(Item item) {
        if (item instanceof Accessory acc) return acc;
        return ACCESSORIES.getOrDefault(item, DEFAULT);
    }

    @Nullable
    public static Accessory getAccessory(Item item) {
        if (item instanceof Accessory acc) return acc;
        return ACCESSORIES.get(item);
    }

    public static Map<Item, Accessory> getAllAccessories() {
        return Collections.unmodifiableMap(ACCESSORIES);
    }

    public static boolean canEquip(ItemStack stack, SlotReference reference) {
        return getAccessoryOrDefault(stack).canEquip(stack, reference);
    }

    public static boolean canUnequip(ItemStack stack, SlotReference reference) {
        return getAccessoryOrDefault(stack).canUnequip(stack, reference);
    }
}
