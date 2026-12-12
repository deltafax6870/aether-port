package com.aetherteam.aether.attachment;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AetherAccessoryAttachment {
    public static final int SIZE = 8;
    public static final int PENDANT_SLOT = 0;
    public static final int CAPE_SLOT = 1;
    public static final int SHIELD_SLOT = 2;
    public static final int RING_SLOT_1 = 3;
    public static final int RING_SLOT_2 = 4;
    public static final int GLOVES_SLOT = 5;
    public static final int MISC_SLOT_1 = 6;
    public static final int MISC_SLOT_2 = 7;

    private final NonNullList<ItemStack> items;

    public static final MapCodec<AetherAccessoryAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(AetherAccessoryAttachment::getItems)
    ).apply(instance, AetherAccessoryAttachment::new));

    public AetherAccessoryAttachment() {
        this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    }

    public AetherAccessoryAttachment(List<ItemStack> list) {
        this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < Math.min(list.size(), SIZE); i++) {
            this.items.set(i, list.get(i).copy());
        }
    }

    public List<ItemStack> getItems() {
        return new ArrayList<>(this.items);
    }

    public ItemStack getItem(int index) {
        if (index >= 0 && index < SIZE) {
            return this.items.get(index);
        }
        return ItemStack.EMPTY;
    }

    public void setItem(int index, ItemStack stack) {
        if (index >= 0 && index < SIZE) {
            this.items.set(index, stack == null ? ItemStack.EMPTY : stack);
        }
    }

    public void copyFrom(AetherAccessoryAttachment other) {
        if (other != null) {
            for (int i = 0; i < SIZE; i++) {
                this.items.set(i, other.getItem(i).copy());
            }
        }
    }

    public void dropAll(LivingEntity entity) {
        if (entity.level().isClientSide()) return;
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.5, entity.getZ(), stack.copy());
                itemEntity.setDefaultPickUpDelay();
                entity.level().addFreshEntity(itemEntity);
                this.items.set(i, ItemStack.EMPTY);
            }
        }
    }

    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    public void clear() {
        for (int i = 0; i < SIZE; i++) {
            this.items.set(i, ItemStack.EMPTY);
        }
    }
}

