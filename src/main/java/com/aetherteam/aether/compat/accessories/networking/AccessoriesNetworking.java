package com.aetherteam.aether.compat.accessories.networking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
public final class AccessoriesNetworking {
    private static CustomPacketPayload payload(Object packet){if(packet instanceof CustomPacketPayload value)return value;throw new IllegalArgumentException("Unsupported internal accessory payload");}
    public static <R> void sendToServer(R packet){net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(payload(packet));}
    public static <R> void sendToPlayer(ServerPlayer player,R packet){net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,payload(packet));}
    public static <R> void sendToTrackingAndSelf(Entity entity,R packet){net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity,payload(packet));}
}
