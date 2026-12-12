package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.event.hooks.DimensionHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Marks the player as being in the process of teleporting to the Aether. This is used for displaying "Ascending to the Aether" in the world loading screen.
 *
 * @see com.aetherteam.aether.client.event.hooks.GuiHooks#drawAetherTravelMessage(Screen, net.minecraft.client.gui.GuiGraphicsExtractor)
 */
public record AetherTravelPacket(boolean displayAetherTravel) implements CustomPacketPayload {
    public static final Type<AetherTravelPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "travel_across_dimensions"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AetherTravelPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        AetherTravelPacket::displayAetherTravel,
        AetherTravelPacket::new);

    @Override
    public Type<AetherTravelPacket> type() {
        return TYPE;
    }

    public static void execute(AetherTravelPacket payload, IPayloadContext context) {
        ClientHandler.execute(payload, context);
    }

    /** Loaded only when a client receives this payload. */
    private static final class ClientHandler {
        private static void execute(AetherTravelPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            DimensionHooks.displayAetherTravel = payload.displayAetherTravel();
        }
    
        }
    }
}
