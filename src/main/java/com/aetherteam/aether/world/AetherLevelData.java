package com.aetherteam.aether.world;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.google.common.collect.ImmutableSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;

/**
 * A wrapper for ServerLevelData. This is used to detach the day cycle from the Overworld and to allow the weather to be
 * set from the Aether. It gets applied to any dimension where the effects are equal to the Aether's dimension type ID.
 * A gamerule wrapper is used to prevent the overworld's weather cycle from being affected by the Aether.
 */
public class AetherLevelData extends DerivedLevelData {
    private final ServerLevel level;
    private final ServerLevelData wrapped;
    private final WrappedGameRules gameRules;

    private long dayTime;

    public AetherLevelData(ServerLevel level, WorldData worldData, ServerLevelData overworldData, long dayTime) {
        super(worldData, overworldData);
        this.level = level;
        this.wrapped = overworldData;
        this.gameRules = new WrappedGameRules(level.getGameRules(), ImmutableSet.of(GameRules.ADVANCE_WEATHER));
        this.dayTime = dayTime;
    }

    /**
     * @return The overworld time in ticks.
     */
    public long getOverworldDayTime() {
        return this.dayTime;
    }

    /**
     * @return The world time in ticks.
     */
    public long getDayTime() {
        return this.dayTime;
    }

    /**
     * Sets the world time.
     *
     * @param time The {@link Long} for the time in ticks.
     */
    public void setDayTime(long time) {
        this.dayTime = time;
    }

    public void setClearWeatherTime(int time) {
        this.level.getWeatherData().setClearWeatherTime(time);
    }

    public void setRaining(boolean raining) {
        this.level.getWeatherData().setRaining(raining);
    }

    public void setRainTime(int time) {
        this.level.getWeatherData().setRainTime(time);
    }

    public void setThundering(boolean thundering) {
        this.level.getWeatherData().setThundering(thundering);
    }

    public void setThunderTime(int time) {
        this.level.getWeatherData().setThunderTime(time);
    }

    public WrappedGameRules getGameRules() {
        return this.gameRules;
    }
}
