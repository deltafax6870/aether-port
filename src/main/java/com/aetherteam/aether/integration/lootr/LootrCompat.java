package com.aetherteam.aether.integration.lootr;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;

public final class LootrCompat {
    private static Boolean hasLootr = null;

    private LootrCompat() {}

    public static boolean isLootrLoaded() {
        if (hasLootr == null) {
            hasLootr = ModList.get().isLoaded("lootr");
        }
        return hasLootr;
    }

    public static boolean shouldUseLootrTextures() {
        if (!isLootrLoaded()) {
            return false;
        }
        try {
            // First attempt: LootrAPI.isVanillaTextures() (Lootr 26.1+)
            try {
                Class<?> apiCls = Class.forName("noobanidus.mods.lootr.common.api.LootrAPI");
                Method m = apiCls.getMethod("isVanillaTextures");
                boolean vanilla = (boolean) m.invoke(null);
                return !vanilla;
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            }

            // Second attempt: LootrClientConfig$Textures.useVanillaTextures
            try {
                Class<?> texturesCls = Class.forName("noobanidus.mods.lootr.common.api.config.LootrClientConfig$Textures");
                Field field = texturesCls.getField("useVanillaTextures");
                boolean vanilla = field.getBoolean(null);
                return !vanilla;
            } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            }

            // Third attempt: legacy ConfigManager.isVanillaTextures()
            try {
                Class<?> cfgCls = Class.forName("noobanidus.mods.lootr.neoforge.config.ConfigManager");
                Method m = cfgCls.getMethod("isVanillaTextures");
                boolean vanilla = (boolean) m.invoke(null);
                return !vanilla;
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            }

            // Default to Lootr textures if Lootr is present
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static Block getLootrChestBlock() {
        if (!isLootrLoaded()) {
            return Blocks.CHEST;
        }
        try {
            Class<?> modBlocksCls = Class.forName("noobanidus.mods.lootr.neoforge.init.ModBlocks");
            Object holder = modBlocksCls.getField("CHEST").get(null);
            if (holder instanceof Supplier<?> s) {
                Object obj = s.get();
                if (obj instanceof Block block) {
                    return block;
                }
            }
        } catch (Throwable ignored) {
        }
        return Blocks.CHEST;
    }
}

