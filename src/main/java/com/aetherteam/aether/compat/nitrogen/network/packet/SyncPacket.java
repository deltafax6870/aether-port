package com.aetherteam.aether.compat.nitrogen.network.packet;

import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.apache.commons.lang3.tuple.Triple;

public abstract class SyncPacket implements CustomPacketPayload {
    protected final String key;
    protected final INBTSynchable.Type type;
    protected final Object value;

    public SyncPacket(Triple<String, INBTSynchable.Type, Object> values) {
        this(values.getLeft(), values.getMiddle(), values.getRight());
    }

    public SyncPacket(String key, INBTSynchable.Type type, Object value) {
        this.key = key;
        this.type = type;
        this.value = value;
    }

    public String getKey() {
        return this.key;
    }

    public INBTSynchable.Type getType() {
        return this.type;
    }

    public Object getValue() {
        return this.value;
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(this.key);
        buf.writeEnum(this.type);
        this.type.write(buf, this.value);
    }

    public static Triple<String, INBTSynchable.Type, Object> decodeValues(RegistryFriendlyByteBuf buf) {
        String key = buf.readUtf();
        INBTSynchable.Type type = buf.readEnum(INBTSynchable.Type.class);
        Object value = type.read(buf);
        return Triple.of(key, type, value);
    }
}
