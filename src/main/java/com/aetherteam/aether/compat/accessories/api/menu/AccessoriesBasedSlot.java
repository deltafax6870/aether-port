package com.aetherteam.aether.compat.accessories.api.menu;

import com.aetherteam.aether.compat.accessories.api.AccessoriesContainer;
import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import com.aetherteam.aether.compat.accessories.impl.ExpandedSimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AccessoriesBasedSlot extends Slot {
    public final LivingEntity entity;
    public final AccessoriesContainer accessoriesContainer;
    private final SlotType slotType;

    public AccessoriesBasedSlot(LivingEntity entity, AccessoriesContainer accessoriesContainer, ExpandedSimpleContainer container, int slotIndex, int x, int y) {
        super(container, slotIndex, x, y);
        this.entity = entity;
        this.accessoriesContainer = accessoriesContainer;
        this.slotType = accessoriesContainer != null ? accessoriesContainer.slotType() : null;
    }

    public static AccessoriesBasedSlot of(LivingEntity entity, SlotType slotType, int slotIndex, int x, int y) {
        return null;
    }

    public String slotName() {
        return this.slotType != null ? this.slotType.name() : "";
    }

    public SlotType slotType() {
        return this.slotType;
    }

    public AccessoriesContainer getContainer() {
        return this.accessoriesContainer;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (this.slotType != null) {
            return this.slotType.isValid(stack);
        }
        return true;
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }

    @Override
    public void set(ItemStack stack) {
        super.set(stack);
        this.setChanged();
    }

    @Override
    public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
        super.setByPlayer(newStack, oldStack);
        this.setChanged();
    }

    @Override
    public void setByPlayer(ItemStack newStack) {
        super.setByPlayer(newStack);
        this.setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }
}
