package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.world.item.ItemStack;

public class FlyingCowRenderState extends WingEntityRenderState {
    public ItemStack saddle = ItemStack.EMPTY;

    public boolean isSaddled() {
        return !saddle.isEmpty();
    }
}
