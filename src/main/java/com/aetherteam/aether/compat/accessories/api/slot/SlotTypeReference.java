package com.aetherteam.aether.compat.accessories.api.slot;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public record SlotTypeReference(String slotName) {
    public SlotTypeReference(Identifier location) {
        this(location.toString());
    }

    public SlotType get(boolean isClient) {
        return SlotType.getOrCreate(this.slotName);
    }

    public SlotType get(Level level) {
        return SlotType.getOrCreate(this.slotName);
    }
}
