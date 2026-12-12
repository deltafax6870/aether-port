package com.aetherteam.aether.compat.accessories.client.gui;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class AccessoriesScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    public AccessoriesScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }
}