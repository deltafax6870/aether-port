package com.aetherteam.aether.compat.accessories.api.menu;

import com.aetherteam.aether.compat.accessories.api.AccessoriesCapability;
import com.aetherteam.aether.compat.accessories.api.AccessoriesContainer;
import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import com.aetherteam.aether.compat.accessories.api.slot.SlotTypeReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class AccessoriesSlotGenerator {
    private final Consumer<Slot> slotConsumer;
    private final int startX;
    private final int startY;
    private final LivingEntity entity;
    private final List<SlotTypeReference> slotTypes;

    public AccessoriesSlotGenerator(Consumer<Slot> slotConsumer, int startX, int startY, LivingEntity entity, List<SlotTypeReference> slotTypes) {
        this.slotConsumer = slotConsumer;
        this.startX = startX;
        this.startY = startY;
        this.entity = entity;
        this.slotTypes = slotTypes;
    }

    public static AccessoriesSlotGenerator of(Consumer<Slot> slotConsumer, int x, int y, LivingEntity entity, SlotTypeReference... slotTypes) {
        return new AccessoriesSlotGenerator(slotConsumer, x, y, entity, Arrays.asList(slotTypes));
    }

    public static AccessoriesSlotGenerator of(Consumer<Slot> slotConsumer, int x, int y, LivingEntity entity, SlotType... slotTypes) {
        List<SlotTypeReference> refs = new ArrayList<>();
        for (SlotType st : slotTypes) {
            if (st != null) refs.add(new SlotTypeReference(st.name()));
        }
        return new AccessoriesSlotGenerator(slotConsumer, x, y, entity, refs);
    }

    public int column() {
        AccessoriesCapability cap = AccessoriesCapability.get(this.entity);
        int currentY = this.startY;
        for (SlotTypeReference ref : this.slotTypes) {
            if (ref == null) continue;
            AccessoriesContainer container = cap != null ? cap.getContainer(ref) : null;
            if (container != null) {
                for (int i = 0; i < container.getSize(); i++) {
                    AccessoriesBasedSlot slot = new AccessoriesBasedSlot(this.entity, container, container.getAccessories(), i, this.startX, currentY);
                    this.slotConsumer.accept(slot);
                    currentY += 18;
                }
            }
        }
        return currentY;
    }

    public int row() {
        AccessoriesCapability cap = AccessoriesCapability.get(this.entity);
        int currentX = this.startX;
        for (SlotTypeReference ref : this.slotTypes) {
            if (ref == null) continue;
            AccessoriesContainer container = cap != null ? cap.getContainer(ref) : null;
            if (container != null) {
                for (int i = 0; i < container.getSize(); i++) {
                    AccessoriesBasedSlot slot = new AccessoriesBasedSlot(this.entity, container, container.getAccessories(), i, currentX, this.startY);
                    this.slotConsumer.accept(slot);
                    currentX += 18;
                }
            }
        }
        return currentX;
    }
}