package com.aetherteam.aether.network.packet.serverbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.command.SunAltarWhitelist;
import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.world.AetherLevelData;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SunAltarUpdatePacket(int dayTime, int timeScale) implements CustomPacketPayload {
    public static final Type<SunAltarUpdatePacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "sun_altar_update"));
    public static final StreamCodec<ByteBuf, SunAltarUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SunAltarUpdatePacket::dayTime,
            ByteBufCodecs.VAR_INT,
            SunAltarUpdatePacket::timeScale,
            SunAltarUpdatePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void execute(SunAltarUpdatePacket payload, IPayloadContext context) {
        Player playerEntity = context.player();
        if (playerEntity.level() instanceof ServerLevel level && (!AetherConfig.SERVER.sun_altar_whitelist.get() || Commands.LEVEL_ADMINS.check(playerEntity.permissions()) || SunAltarWhitelist.INSTANCE.isWhiteListed(playerEntity))) {
            boolean canControl = AetherConfig.SERVER.sun_altar_dimensions.get().contains(level.dimension().identifier().toString())
                    || (AetherConfig.SERVER.sync_aether_time.get() && (level.dimension() == Level.OVERWORLD || level.dimension() == AetherDimensions.AETHER_LEVEL));
            if (canControl) {
                ServerClockManager clockManager = level.getServer().clockManager();
                Holder<WorldClock> clock = level.dimensionType().defaultClock()
                        .orElseGet(() -> level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD));
                long currentTicks = clockManager.getTotalTicks(clock);
                var dayBase = currentTicks / (long) payload.timeScale();
                var dayTime = (dayBase * payload.timeScale()) + payload.dayTime();
                clockManager.setTotalTicks(clock, dayTime);

                if (level.hasData(AetherDataAttachments.AETHER_TIME)) {
                    level.getData(AetherDataAttachments.AETHER_TIME).setDayTime(dayTime);
                }
                if (level.getLevelData() instanceof AetherLevelData aetherLevelData) {
                    aetherLevelData.setDayTime(dayTime);
                }

                if (AetherConfig.SERVER.sync_aether_time.get()) {
                    Holder<WorldClock> overworldClock = level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
                    if (!clock.equals(overworldClock)) {
                        clockManager.setTotalTicks(overworldClock, dayTime);
                    }
                    ServerLevel aetherLevel = level.getServer().getLevel(AetherDimensions.AETHER_LEVEL);
                    if (aetherLevel != null) {
                        Holder<WorldClock> aetherClock = aetherLevel.dimensionType().defaultClock().orElse(null);
                        if (aetherClock != null && !clock.equals(aetherClock)) {
                            clockManager.setTotalTicks(aetherClock, dayTime);
                        }
                        if (aetherLevel.hasData(AetherDataAttachments.AETHER_TIME)) {
                            aetherLevel.getData(AetherDataAttachments.AETHER_TIME).setDayTime(dayTime);
                        }
                        if (aetherLevel.getLevelData() instanceof AetherLevelData aetherData) {
                            aetherData.setDayTime(dayTime);
                        }
                    }
                }
                level.getServer().getPlayerList().broadcastAll(clockManager.createFullSyncPacket());
            }
        }
    }
}
