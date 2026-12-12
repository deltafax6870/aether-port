package com.aetherteam.aether.compat.accessories.impl.slot;

import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class SlotReferenceImpl implements SlotReference {
    private final LivingEntity entity;
    private final String slotName;
    private final int slot;
    private ItemStack stack = ItemStack.EMPTY;
    private java.util.function.Supplier<ItemStack> getter;
    private java.util.function.Consumer<ItemStack> setter;

    public SlotReferenceImpl(LivingEntity entity, String slotName, int slot) {
        this.entity = entity;
        this.slotName = slotName;
        this.slot = slot;
    }

    public SlotReferenceImpl(LivingEntity entity, String slotName, int slot, java.util.function.Supplier<ItemStack> getter, java.util.function.Consumer<ItemStack> setter) {
        this(entity, slotName, slot);
        this.getter = getter;
        this.setter = setter;
    }

    @Override
    public LivingEntity entity() {
        return this.entity;
    }

    @Override
    public String slotName() {
        return this.slotName;
    }

    @Override
    public int slot() {
        return this.slot;
    }

    @Override
    public ItemStack getStack() {
        if (this.getter != null) return this.getter.get();
        return this.stack;
    }

    @Override
    public void setStack(ItemStack stack) {
        if (this.setter != null) {
            this.setter.accept(stack);
        } else {
            this.stack = stack;
        }
    }
}