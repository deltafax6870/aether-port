package com.aetherteam.aether.compat.accessories.api.slot;

import com.aetherteam.aether.compat.accessories.impl.slot.SlotReferenceImpl;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface SlotReference {
    static SlotReference of(LivingEntity livingEntity, String slotName, int slot) {
        return new SlotReferenceImpl(livingEntity, slotName, slot);
    }

    LivingEntity entity();

    String slotName();

    int slot();

    ItemStack getStack();

    void setStack(ItemStack stack);

    default void breakStack() {
        setStack(ItemStack.EMPTY);
    }

    default SlotTypeReference type() {
        return new SlotTypeReference(slotName());
    }

    default String createSlotPath() {
        return slotName().replace(":", "-") + "/" + slot();
    }
}
