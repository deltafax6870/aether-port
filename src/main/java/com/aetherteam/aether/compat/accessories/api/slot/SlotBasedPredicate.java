package com.aetherteam.aether.compat.accessories.api.slot;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

@FunctionalInterface
public interface SlotBasedPredicate {
    boolean isValid(ItemStack stack);

    static SlotBasedPredicate ofItem(Predicate<Item> predicate) {
        return stack -> predicate.test(stack.getItem());
    }

    static SlotBasedPredicate ofStack(Predicate<ItemStack> predicate) {
        return predicate::test;
    }
}