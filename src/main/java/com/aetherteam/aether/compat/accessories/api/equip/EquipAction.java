package com.aetherteam.aether.compat.accessories.api.equip;

import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import net.minecraft.world.item.ItemStack;

public class EquipAction {
    public static final EquipAction CANNOT_EQUIP = new EquipAction(null);

    private final SlotReference reference;

    public EquipAction(SlotReference reference) {
        this.reference = reference;
    }

    public void equipStack(ItemStack stack) {
        if (this.reference != null) {
            this.reference.setStack(stack);
        }
    }
}