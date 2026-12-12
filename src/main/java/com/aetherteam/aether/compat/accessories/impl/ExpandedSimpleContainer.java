package com.aetherteam.aether.compat.accessories.impl;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;

public class ExpandedSimpleContainer extends SimpleContainer {
    private BiConsumer<Integer, ItemStack> changeCallback;

    public ExpandedSimpleContainer(int size) {
        super(size);
    }

    public void setChangeCallback(BiConsumer<Integer, ItemStack> callback) {
        this.changeCallback = callback;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        super.setItem(index, stack);
        if (this.changeCallback != null) {
            this.changeCallback.accept(index, stack);
        }
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack stack = super.removeItem(index, count);
        if (this.changeCallback != null) {
            this.changeCallback.accept(index, getItem(index));
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        ItemStack stack = super.removeItemNoUpdate(index);
        if (this.changeCallback != null) {
            this.changeCallback.accept(index, getItem(index));
        }
        return stack;
    }
}
