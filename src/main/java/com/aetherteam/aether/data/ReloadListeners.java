package com.aetherteam.aether.data;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.FreezingBlock;
import com.aetherteam.aether.item.AetherItems;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

import java.util.Map;

public class ReloadListeners {
    /**
     * @see Aether#eventSetup(IEventBus)
     */
    public static void reloadListenerSetup(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(Aether.MODID, "recipe_listener"), new RecipeReloadListener());
        event.addListener(Identifier.fromNamespaceAndPath(Aether.MODID, "banner_listener"), new BannerReloadListener());
    }

    public static class RecipeReloadListener extends SimpleJsonResourceReloadListener<JsonElement> {
        public RecipeReloadListener() {
            super(ExtraCodecs.JSON, FileToIdConverter.registry(Registries.RECIPE));
        }

        /**
         * Resets the block caches for {@link FreezingBlock} recipes.
         */
        @Override
        protected void apply(Map<Identifier, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
            FreezingBlock.cachedBlocks.clear();
            FreezingBlock.cachedResults.clear();
        }
    }

    public static class BannerReloadListener extends SimpleJsonResourceReloadListener<JsonElement> {
        public BannerReloadListener() {
            super(ExtraCodecs.JSON, FileToIdConverter.registry(Registries.BANNER_PATTERN));
        }

        @Override
        protected void apply(Map<Identifier, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
            AetherItems.SWET_BANNER = null;
        }
    }
}
