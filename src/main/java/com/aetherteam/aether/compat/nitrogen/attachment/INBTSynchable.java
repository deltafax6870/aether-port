package com.aetherteam.aether.compat.nitrogen.attachment;

import com.aetherteam.aether.compat.nitrogen.network.packet.SyncPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.apache.commons.lang3.tuple.Triple;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface INBTSynchable {
    enum Direction {
        CLIENT,
        SERVER,
        DIMENSION,
        PLAYER
    }

    enum Type {
        BOOLEAN,
        INT,
        FLOAT,
        DOUBLE,
        STRING,
        LONG,
        UUID;

        public void write(RegistryFriendlyByteBuf buf, Object value) {
            switch (this) {
                case BOOLEAN -> buf.writeBoolean((Boolean) value);
                case INT -> buf.writeInt((Integer) value);
                case FLOAT -> buf.writeFloat((Float) value);
                case DOUBLE -> buf.writeDouble((Double) value);
                case STRING -> buf.writeUtf((String) value);
                case LONG -> buf.writeLong((Long) value);
                case UUID -> buf.writeUUID((UUID) value);
            }
        }

        public Object read(RegistryFriendlyByteBuf buf) {
            return switch (this) {
                case BOOLEAN -> buf.readBoolean();
                case INT -> buf.readInt();
                case FLOAT -> buf.readFloat();
                case DOUBLE -> buf.readDouble();
                case STRING -> buf.readUtf();
                case LONG -> buf.readLong();
                case UUID -> buf.readUUID();
            };
        }
    }

    Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> getSynchableFunctions();

    default SyncPacket getSyncPacket(int entityID, String key, Type type, Object value) {
        return null;
    }

    default void setSynched(int entityID, Direction direction, String key, Object value) {
        this.setSynched(entityID, direction, key, value, (net.minecraft.world.level.Level) null);
    }

    default void setSynched(int entityID, Direction direction, String key, Object value, net.minecraft.world.level.Level level) {
        Triple<Type, Consumer<Object>, Supplier<Object>> triple = this.getSynchableFunctions().get(key);
        if (triple != null) {
            triple.getMiddle().accept(value);
            SyncPacket packet = this.getSyncPacket(entityID, key, triple.getLeft(), value);
            if (packet != null) {
                if (direction == Direction.CLIENT) {
                    PacketDistributor.sendToAllPlayers(packet);
                } else if (direction == Direction.SERVER) {
                    ClientPacketDistributor.sendToServer(packet);
                } else if (direction == Direction.DIMENSION) {
                    if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        PacketDistributor.sendToPlayersInDimension(serverLevel, packet);
                    } else {
                        PacketDistributor.sendToAllPlayers(packet);
                    }
                }
            }
        }
    }

    default void setSynched(int entityID, Direction direction, String key, Object value, net.minecraft.server.level.ServerPlayer player) {
        Triple<Type, Consumer<Object>, Supplier<Object>> triple = this.getSynchableFunctions().get(key);
        if (triple != null) {
            triple.getMiddle().accept(value);
            SyncPacket packet = this.getSyncPacket(entityID, key, triple.getLeft(), value);
            if (packet != null && player != null) {
                PacketDistributor.sendToPlayer(player, packet);
            }
        }
    }

    default void forceSync(int entityID, Direction direction) {
        for (Map.Entry<String, Triple<Type, Consumer<Object>, Supplier<Object>>> entry : this.getSynchableFunctions().entrySet()) {
            String key = entry.getKey();
            Triple<Type, Consumer<Object>, Supplier<Object>> triple = entry.getValue();
            Object val = triple.getRight().get();
            if (val != null) {
                SyncPacket packet = this.getSyncPacket(entityID, key, triple.getLeft(), val);
                if (packet != null) {
                    if (direction == Direction.CLIENT) {
                        PacketDistributor.sendToAllPlayers(packet);
                    } else if (direction == Direction.SERVER) {
                        ClientPacketDistributor.sendToServer(packet);
                    }
                }
            }
        }
    }
}
