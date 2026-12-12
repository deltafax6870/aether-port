package com.aetherteam.aether.item.accessories;

import com.aetherteam.aether.block.dispenser.AetherDispenseBehaviors;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.compat.accessories.api.Accessory;
import com.aetherteam.aether.compat.accessories.api.AccessoriesCapability;
import com.aetherteam.aether.compat.accessories.api.SoundEventData;
import com.aetherteam.aether.compat.accessories.api.equip.EquipAction;
import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.Nullable;

public class AccessoryItem extends Item implements Accessory {
    private final Holder<SoundEvent> soundEventSupplier;

    public AccessoryItem(Properties properties) {
        this(AetherSoundEvents.ITEM_ACCESSORY_EQUIP_GENERIC, properties);
    }

    public AccessoryItem(Holder<SoundEvent> soundEventSupplier, Properties properties) {
        super(properties);
        this.soundEventSupplier = soundEventSupplier;
        DispenserBlock.registerBehavior(this, AetherDispenseBehaviors.DISPENSE_ACCESSORY_BEHAVIOR); // Behavior to allow accessories to be equipped from a Dispenser.
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack) {
        return true;
    }

    @Override
    public @Nullable SoundEventData getEquipSound(ItemStack stack, SlotReference reference) {
        return new SoundEventData(this.soundEventSupplier, 1.0F, 1.0F);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability != null && this.canEquipFromUse(stack)) {
            Pair<SlotReference, EquipAction> equipReference = capability.canEquipAccessory(stack, true);
            if (equipReference != null && equipReference.second() != null) {
                if (!level.isClientSide()) {
                    ItemStack toEquip = stack.split(1);
                    this.onEquipFromUse(toEquip, equipReference.first());
                    equipReference.second().equipStack(toEquip);
                    SoundEventData soundData = this.getEquipSound(toEquip, equipReference.first());
                    if (soundData != null && soundData.sound() != null) {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(), soundData.sound().value(), SoundSource.PLAYERS, soundData.volume(), soundData.pitch());
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.use(level, player, hand);
    }
}
