package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherAccessoryAttachment;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.compat.accessories.api.AccessoriesCapability;
import com.aetherteam.aether.compat.accessories.api.AetherAccessoryCapabilityHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record AetherAccessorySyncPacket(int entityID, List<ItemStack> items) implements CustomPacketPayload {
    public static final Type<AetherAccessorySyncPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "sync_accessories"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AetherAccessorySyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            AetherAccessorySyncPacket::entityID,
            ItemStack.OPTIONAL_LIST_STREAM_CODEC,
            AetherAccessorySyncPacket::items,
            AetherAccessorySyncPacket::new
    );

    @Override
    public Type<AetherAccessorySyncPacket> type() {
        return TYPE;
    }

    public static void execute(AetherAccessorySyncPacket payload, IPayloadContext context) {
        ClientHandler.execute(payload, context);
    }

    /** Loaded only when a client receives this payload. */
    private static final class ClientHandler {
        private static void execute(AetherAccessorySyncPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (Minecraft.getInstance().level != null) {
                Entity entity = Minecraft.getInstance().level.getEntity(payload.entityID());
                if (entity == null && Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == payload.entityID()) {
                    entity = Minecraft.getInstance().player;
                }
                if (entity instanceof LivingEntity livingEntity) {
                    AetherAccessoryAttachment attachment = livingEntity.getData(AetherDataAttachments.AETHER_ACCESSORIES);
                    if (attachment != null) {
                        for (int i = 0; i < Math.min(payload.items().size(), AetherAccessoryAttachment.SIZE); i++) {
                            attachment.setItem(i, payload.items().get(i));
                        }
                    }
                    AccessoriesCapability capability = AccessoriesCapability.get(livingEntity);
                    if (capability instanceof AetherAccessoryCapabilityHolder holder) {
                        holder.refreshFromAttachment();
                    }
                }
            }
        });
    
        }
    }
}

