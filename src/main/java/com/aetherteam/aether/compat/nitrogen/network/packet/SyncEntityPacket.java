package com.aetherteam.aether.compat.nitrogen.network.packet;

import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import org.apache.commons.lang3.tuple.Triple;
import oshi.util.tuples.Quartet;

import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class SyncEntityPacket<T extends INBTSynchable> extends SyncPacket {
    protected final int entityID;

    public SyncEntityPacket(Quartet<Integer, String, INBTSynchable.Type, Object> values) {
        this(values.getA(), values.getB(), values.getC(), values.getD());
    }

    public SyncEntityPacket(int entityID, String key, INBTSynchable.Type type, Object value) {
        super(key, type, value);
        this.entityID = entityID;
    }

    public int getEntityID() {
        return this.entityID;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.entityID);
        super.write(buf);
    }

    public static Quartet<Integer, String, INBTSynchable.Type, Object> decodeEntityValues(RegistryFriendlyByteBuf buf) {
        int entityID = buf.readVarInt();
        Triple<String, INBTSynchable.Type, Object> triple = SyncPacket.decodeValues(buf);
        return new Quartet<>(entityID, triple.getLeft(), triple.getMiddle(), triple.getRight());
    }

    public abstract Supplier<AttachmentType<T>> getAttachment();

    public static <T extends INBTSynchable> void execute(SyncEntityPacket<T> payload, Player player) {
        if (player != null && player.level() != null) {
            Entity target = player.level().getEntity(payload.getEntityID());
            if (target != null) {
                T attachment = target.getData(payload.getAttachment().get());
                if (attachment != null) {
                    Triple<INBTSynchable.Type, Consumer<Object>, Supplier<Object>> func = attachment.getSynchableFunctions().get(payload.getKey());
                    if (func != null) {
                        func.getMiddle().accept(payload.getValue());
                    }
                }
            }
        }
    }
}
