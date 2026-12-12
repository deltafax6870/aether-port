package com.aetherteam.aether.compat.accessories.api.client;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class AccessoriesRendererRegistry {
    private static final Map<Item, Supplier<AccessoryRenderer>> RENDERERS = new ConcurrentHashMap<>();
    private static final Map<Item, AccessoryRenderer> CACHED = new ConcurrentHashMap<>();

    public static void registerRenderer(Item item, Supplier<AccessoryRenderer> supplier) {
        RENDERERS.put(item, supplier);
    }

    public static void registerNoRenderer(Item item) {
        RENDERERS.remove(item);
    }

    public static boolean hasRenderer(Item item) {
        return RENDERERS.containsKey(item);
    }

    public static AccessoryRenderer getRender(ItemStack stack) {
        return getRender(stack.getItem());
    }

    public static AccessoryRenderer getRender(Item item) {
        return CACHED.computeIfAbsent(item, i -> {
            Supplier<AccessoryRenderer> sup = RENDERERS.get(i);
            return sup != null ? sup.get() : null;
        });
    }
}