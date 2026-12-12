package com.aetherteam.aether.compat.accessories.api;

import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import com.aetherteam.aether.compat.accessories.impl.ExpandedSimpleContainer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AccessoriesContainer {
    private final AccessoriesCapability capability;
    private final String slotName;
    private final ExpandedSimpleContainer accessories;
    private final ExpandedSimpleContainer cosmeticAccessories;
    private final List<Boolean> renderOptions;

    public AccessoriesContainer(AccessoriesCapability capability, String slotName, int size) {
        this.capability = capability;
        this.slotName = slotName;
        this.accessories = new ExpandedSimpleContainer(size);
        this.cosmeticAccessories = new ExpandedSimpleContainer(size);
        this.renderOptions = new ArrayList<>(Collections.nCopies(size, true));
    }

    public AccessoriesCapability capability() {
        return this.capability;
    }

    public String getSlotName() {
        return this.slotName;
    }

    public SlotType slotType() {
        return SlotType.getOrCreate(this.slotName);
    }

    public ExpandedSimpleContainer getAccessories() {
        return this.accessories;
    }

    public ExpandedSimpleContainer getCosmeticAccessories() {
        return this.cosmeticAccessories;
    }

    public List<Boolean> renderOptions() {
        return this.renderOptions;
    }

    public boolean shouldRender(int slot) {
        if (slot >= 0 && slot < this.renderOptions.size()) {
            return this.renderOptions.get(slot);
        }
        return true;
    }

    public void setRender(int slot, boolean render) {
        if (slot >= 0 && slot < this.renderOptions.size()) {
            this.renderOptions.set(slot, render);
        }
    }

    public int getSize() {
        return this.accessories.getContainerSize();
    }

    public void markChanged() {}

    public void update() {}
}