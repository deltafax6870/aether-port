package com.aetherteam.aether.client.event.hooks;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherTimeAttachment;
import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.item.EquipmentUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.apache.commons.lang3.tuple.Triple;

import javax.annotation.Nullable;

public class DimensionClientHooks {

    public static boolean isAetherLevel(@Nullable Level level) {
        return level != null && (level.dimension().equals(AetherDimensions.AETHER_LEVEL) || level.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE));
    }

    /**
     * Halves the far fog distance in the Aether to add to the dimension's ambience, similar to beta.
     *
     * @param camera      The {@link Camera} for rendering the fog.
     * @param farDistance The far distance for the fog, as a {@link Float}.
     * @return The new far distance for the fog, as a {@link Float}.
     * @see com.aetherteam.aether.client.event.listeners.DimensionClientListener#onRenderFog(ViewportEvent.RenderFog)
     */
    @Nullable
    public static Float renderNearFog(Camera camera, float farDistance) {
        if (camera.entity() != null && camera.entity().level() instanceof ClientLevel clientLevel) {
            if (isAetherLevel(clientLevel)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.ATMOSPHERIC) {
                    return farDistance / 2.0F;
                }
            }
        }
        return null;
    }

    /**
     * Increases the view distance while in lava when wearing Phoenix Armor.
     *
     * @param camera       The {@link Camera} for rendering the fog.
     * @param nearDistance The near distance for the fog, as a {@link Float}.
     * @return The new near distance for the fog, as a {@link Float}.
     * @see com.aetherteam.aether.client.event.listeners.DimensionClientListener#onRenderFog(ViewportEvent.RenderFog)
     */
    @Nullable
    public static Float reduceLavaFog(Camera camera, float nearDistance) {
        if (camera.entity() != null && camera.entity().level() instanceof ClientLevel) {
            if (camera.entity() instanceof LivingEntity livingEntity && EquipmentUtil.hasFullPhoenixSet(livingEntity)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.LAVA) {
                    return nearDistance * 5.0F;
                }
            }
        }
        return null;
    }

    /**
     * Prevents the sky fog from turning black near the void in the Aether.
     * This works with any dimension using the Aether's dimension effects.
     *
     * @param camera The {@link Camera} for rendering the fog.
     * @param red    The red value of the fog color, as a {@link Float}.
     * @param green  The green value of the fog color, as a {@link Float}.
     * @param blue   The blue value of the fog color, as a {@link Float}.
     * @return A {@link Triple} of {@link Float}s, containing the RGB values for the fog color.
     * @see com.aetherteam.aether.client.event.listeners.DimensionClientListener#onRenderFogColor(ViewportEvent.ComputeFogColor)
     */
    @Nullable
    public static Triple<Float, Float, Float> renderFogColors(Camera camera, float red, float green, float blue) {
        if (camera.entity() != null && camera.entity().level() instanceof ClientLevel clientLevel) {
            if (isAetherLevel(clientLevel)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.ATMOSPHERIC) {
                    if (red < 0.05F && green < 0.05F && blue < 0.05F) {
                        return Triple.of(0.5765F, 0.5765F, 0.7373F);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Makes the sky fog less dark in the Aether during weather.
     *
     * @param camera The {@link Camera} for rendering the fog.
     * @param red    The red value of the fog color, as a {@link Float}.
     * @param green  The green value of the fog color, as a {@link Float}.
     * @param blue   The blue value of the fog color, as a {@link Float}.
     * @return A {@link Triple} of {@link Float}s, containing the RGB values for the fog color.
     * @see com.aetherteam.aether.client.event.listeners.DimensionClientListener#onRenderFogColor(ViewportEvent.ComputeFogColor)
     */
    @Nullable
    public static Triple<Float, Float, Float> adjustWeatherFogColors(Camera camera, float red, float green, float blue) {
        if (camera.entity() != null && camera.entity().level() instanceof ClientLevel clientLevel) {
            if (isAetherLevel(clientLevel)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.ATMOSPHERIC) {
                    int defaultFogColor = camera.attributeProbe().getValue(EnvironmentAttributes.FOG_COLOR, 1.0F);
                    Vec3 defaultSky = new Vec3(ARGB.vector3fFromRGB24(defaultFogColor));
                    float rainLevel = clientLevel.getRainLevel(1.0F);
                    float thunderLevel = clientLevel.getThunderLevel(1.0F);
                    if (rainLevel > 0.0F) {
                        float f14 = 1.0F + rainLevel * 0.8F;
                        float f17 = 1.0F + rainLevel * 0.56F;
                        red *= f14;
                        green *= f14;
                        blue *= f17;
                    }
                    if (thunderLevel > 0.0F) {
                        float f18 = 1.0F + thunderLevel * 0.66F;
                        float f19 = 1.0F + thunderLevel * 0.76F;
                        red *= f18;
                        green *= f18;
                        blue *= f19;
                    }
                    red = (float) Math.min(red, defaultSky.x());
                    green = (float) Math.min(green, defaultSky.y());
                    blue = (float) Math.min(blue, defaultSky.z());
                    return Triple.of(red, green, blue);
                }
            }
        }
        return null;
    }

    /**
     * Ticks time in clientside Aether levels.
     *
     * @see com.aetherteam.aether.client.event.listeners.DimensionClientListener#onClientTick(ClientTickEvent.Post)
     */
    public static void tickTime() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && !Minecraft.getInstance().isPaused() && isAetherLevel(level)) {
            AetherTimeAttachment data = level.getData(AetherDataAttachments.AETHER_TIME);
            if (!data.isTimeSynced()) {
                data.tickTime(level);
            }
        }
    }
}
