package com.aetherteam.aether.compat.accessories.networking.server;
import com.aetherteam.aether.compat.accessories.api.AccessoriesCapability;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.world.entity.player.Player;
public record NukeAccessories() implements CustomPacketPayload {
    public static final Type<NukeAccessories> TYPE=new Type<>(Identifier.fromNamespaceAndPath("aether","reset_accessories"));
    public static final StreamCodec<RegistryFriendlyByteBuf,NukeAccessories> STREAM_CODEC=StreamCodec.unit(new NukeAccessories());
    @Override public Type<NukeAccessories> type(){return TYPE;}
    public static void execute(NukeAccessories packet,IPayloadContext context){context.enqueueWork(()->handlePacket(packet,context.player()));}
    public static void handlePacket(NukeAccessories packet,Player player){if(player instanceof net.minecraft.server.level.ServerPlayer&&player.isCreative()){var capability=AccessoriesCapability.get(player);if(capability!=null)capability.reset(true);}}
}
