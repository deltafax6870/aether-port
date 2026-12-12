package com.aetherteam.aether.compat.nitrogen.network.packet;

import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import org.apache.commons.lang3.tuple.Triple;

import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class SyncLevelPacket<T extends INBTSynchable> extends SyncPacket {

    public SyncLevelPacket(Triple<String, INBTSynchable.Type, Object> values) {
        super(values);
    }

    public SyncLevelPacket(String key, INBTSynchable.Type type, Object value) {
        super(key, type, value);
    }

    public abstract Supplier<AttachmentType<T>> getAttachment();

    public static <T extends INBTSynchable> void execute(SyncLevelPacket<T> payload, Player player) {
        if (player != null && player.level() != null) {
            T attachment = player.level().getData(payload.getAttachment().get());
            if (attachment != null) {
                Triple<INBTSynchable.Type, Consumer<Object>, Supplier<Object>> func = attachment.getSynchableFunctions().get(payload.getKey());
                if (func != null) {
                    func.getMiddle().accept(payload.getValue());
                }
            }
        }
    }
}
