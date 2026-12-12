package com.aetherteam.aether.client.event.listeners;

import com.aetherteam.aether.client.AetherClient;
import com.aetherteam.aether.client.event.hooks.DimensionClientHooks;
import net.minecraft.client.Camera;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.apache.commons.lang3.tuple.Triple;

public class DimensionClientListener {
    /**
     * @see AetherClient#eventSetup(IEventBus) 
     */
    public static void listen(IEventBus bus) {
        bus.addListener(DimensionClientListener::onRenderFog);
        bus.addListener(DimensionClientListener::onRenderFogColor);
        bus.addListener(DimensionClientListener::onExtractLevelRenderState);
        bus.addListener(DimensionClientListener::onClientTick);
    }

    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Camera camera = event.getCamera();
        Float renderNearFog = DimensionClientHooks.renderNearFog(camera, event.getFarPlaneDistance());
        if (renderNearFog != null) {
            event.setNearPlaneDistance(renderNearFog);
        }
        Float reduceLavaFog = DimensionClientHooks.reduceLavaFog(camera, event.getNearPlaneDistance());
        if (reduceLavaFog != null) {
            event.setNearPlaneDistance(reduceLavaFog);
            event.setFarPlaneDistance(reduceLavaFog * 4);
        }
    }

    public static void onRenderFogColor(ViewportEvent.ComputeFogColor event) {
        Camera camera = event.getCamera();
        Triple<Float, Float, Float> renderFogColors = DimensionClientHooks.renderFogColors(camera, event.getRed(), event.getGreen(), event.getBlue());
        if (renderFogColors != null) {
            event.setRed(renderFogColors.getLeft());
            event.setGreen(renderFogColors.getMiddle());
            event.setBlue(renderFogColors.getRight());
        }
        Triple<Float, Float, Float> adjustWeatherFogColors = DimensionClientHooks.adjustWeatherFogColors(camera, event.getRed(), event.getGreen(), event.getBlue());
        if (adjustWeatherFogColors != null) {
            event.setRed(adjustWeatherFogColors.getLeft());
            event.setGreen(adjustWeatherFogColors.getMiddle());
            event.setBlue(adjustWeatherFogColors.getRight());
        }
    }

    public static void onExtractLevelRenderState(ExtractLevelRenderStateEvent event) {
        if (DimensionClientHooks.isAetherLevel(event.getLevel())) {
            event.getRenderState().skyRenderState.shouldRenderDarkDisc = false;
            event.getRenderState().skyRenderState.rainBrightness = 1.0F;
            event.getRenderState().weatherRenderState.reset();
            if (event.getRenderState().skyRenderState.skyColor == 0) {
                event.getRenderState().skyRenderState.skyColor = 0xc0_c0_ff;
            }
        }
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        DimensionClientHooks.tickTime();
    }
}
