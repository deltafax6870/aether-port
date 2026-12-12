package com.aetherteam.aether.client.event.listeners;

import com.aetherteam.aether.client.AetherClient;
import com.aetherteam.aether.client.event.hooks.LevelClientHooks;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public class LevelClientListener {
    /**
     * @see AetherClient#eventSetup(IEventBus) 
     */
    public static void listen(IEventBus bus) {
        bus.addListener(LevelClientListener::onRenderLevelLast);
    }

    /**
     * @see LevelClientHooks#renderDungeonBlockOverlays(RenderLevelStageEvent.AfterTranslucentParticles, Minecraft)
     */
    public static void onRenderLevelLast(RenderLevelStageEvent.AfterTranslucentParticles event) {
        LevelClientHooks.renderDungeonBlockOverlays(event, Minecraft.getInstance());
    }
}
