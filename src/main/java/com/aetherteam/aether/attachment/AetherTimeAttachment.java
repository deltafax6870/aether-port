package com.aetherteam.aether.attachment;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.network.packet.AetherTimeSyncPacket;
import com.aetherteam.aether.world.AetherLevelData;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import com.aetherteam.aether.compat.nitrogen.network.packet.SyncPacket;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.tuple.Triple;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Capability class to store data for the Aether's custom day/night cycle.
 * This capability only has an effect on levels where the dimension type's effects are set to the Aether's.
 *
 * @see com.aetherteam.aether.event.hooks.CapabilityHooks.AetherTimeHooks
 */
public class AetherTimeAttachment implements INBTSynchable {
    private static int ticksPerDayMultiplier = -1;
    private long dayTime = -1;
    private boolean isEternalDay = true;
    private boolean shouldWait = false;

    /**
     * Stores the following methods as able to be synced between client and server and vice-versa.
     */
    private final Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> synchableFunctions = Map.ofEntries(
            Map.entry("setEternalDay", Triple.of(Type.BOOLEAN, (object) -> this.setEternalDay((boolean) object), this::isEternalDay)),
            Map.entry("setShouldWait", Triple.of(Type.BOOLEAN, (object) -> this.setShouldWait((boolean) object), this::getShouldWait))
    );

    public static final MapCodec<AetherTimeAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.LONG.fieldOf("day_time").forGetter(AetherTimeAttachment::getDayTime),
            Codec.BOOL.fieldOf("eternal_day").forGetter(AetherTimeAttachment::isEternalDay),
            Codec.BOOL.fieldOf("should_wait").forGetter(AetherTimeAttachment::getShouldWait)
    ).apply(instance, AetherTimeAttachment::new));

    protected AetherTimeAttachment() {

    }

    private AetherTimeAttachment(long time, boolean eternalDay, boolean shouldWait) {
        this.setDayTime(time);
        this.setEternalDay(eternalDay);
        this.setShouldWait(shouldWait);
    }

    @Override
    public Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> getSynchableFunctions() {
        return this.synchableFunctions;
    }

    public static final long NOON_TICK = 6000L;
    public static final long DAY_PERIOD = 24000L;

    /**
     * Used to increment the time in Aether levels.
     */
    public long tickTime(Level level) {
        long dayTime = level.getDefaultClockTime();
        if (this.getDayTime() == -1 && !AetherConfig.SERVER.disable_eternal_day.get()) {
            dayTime = NOON_TICK;
        }
        dayTime = this.configsChanged(dayTime);
        if (!this.isTimeSynced()) {
            if (this.isEternalDay() || this.getShouldWait()) {
                long currentPeriod = dayTime % DAY_PERIOD;
                if (currentPeriod != NOON_TICK) {
                    long diff = NOON_TICK - currentPeriod;
                    if (diff > DAY_PERIOD / 2) diff -= DAY_PERIOD;
                    if (diff < -DAY_PERIOD / 2) diff += DAY_PERIOD;
                    long target = Mth.clamp(diff, -10, 10);
                    dayTime += target;
                }
                if (!level.isClientSide() && level.getLevelData() instanceof AetherLevelData aetherLevelData) {
                    if (AetherConfig.SERVER.sync_aether_time.get()) {
                        if (aetherLevelData.getOverworldDayTime() == aetherLevelData.getDayTime()) {
                            this.setSynched(-1, Direction.DIMENSION, "setShouldWait", false, level);
                        }
                    } else if (this.getShouldWait()) {
                        this.setSynched(-1, Direction.DIMENSION, "setShouldWait", false, level);
                    }
                }
            } else {
                int multiplier = getTicksPerDayMultiplier();
                if (multiplier <= 1 || level.getGameTime() % multiplier == 0) {
                    dayTime++;
                }
            }
        }
        this.setDayTime(dayTime);
        return dayTime;
    }

    private long configsChanged(long time) {
        int multiplier = configMultiplier();
        if (ticksPerDayMultiplier != multiplier) {
            ticksPerDayMultiplier = multiplier;
        }
        return time;
    }

    /**
     * Sends the eternal day value to the client dimension.
     */
    public void updateEternalDay(Level level) {
        this.setSynched(-1, Direction.DIMENSION, "setEternalDay", this.isEternalDay, level);
    }

    /**
     * Sends the eternal day value to the client player.
     */
    public void updateEternalDay(ServerPlayer player) {
        this.setSynched(player.getId(), Direction.PLAYER, "setEternalDay", this.isEternalDay, player);
    }

    public void setDayTime(long time) {
        this.dayTime = time;
    }

    /**
     * @return A {@link Long} for the time in the Aether.
     */
    public long getDayTime() {
        return this.dayTime;
    }

    public void setEternalDay(boolean isEternalDay) {
        this.isEternalDay = isEternalDay;
    }

    /**
     * @return Whether eternal day is active, as a {@link Boolean}.
     */
    public boolean isEternalDay() {
        return this.isEternalDay;
    }

    public void setShouldWait(boolean shouldWait) {
        this.shouldWait = shouldWait;
    }

    /**
     * @return Whether there should be a wait to disable eternal day, as a {@link Boolean}.
     */
    public boolean getShouldWait() {
        return this.shouldWait;
    }

    public boolean isTimeSynced() {
        return AetherConfig.SERVER.sync_aether_time.get() && !this.isEternalDay() && !this.getShouldWait();
    }

    @Override
    public SyncPacket getSyncPacket(int entityID, String key, Type type, Object value) {
        return new AetherTimeSyncPacket(key, type, value);
    }

    public static int getTicksPerDayMultiplier() {
        if (ticksPerDayMultiplier < 0) {
            ticksPerDayMultiplier = AetherConfig.SERVER.normal_length_aether_time.get() || AetherConfig.SERVER.sync_aether_time.get() ? 1 : 3;
        }
        return ticksPerDayMultiplier;
    }

    public static int getTicksPerDay() {
        return 24000 * getTicksPerDayMultiplier(); // Time in ticks of how long a day/night cycle lasts.
    }

    public static int configMultiplier() {
        return AetherConfig.SERVER.normal_length_aether_time.get() || AetherConfig.SERVER.sync_aether_time.get() ? 1 : 3;
    }
}
