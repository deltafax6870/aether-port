package com.aetherteam.aether.compat.accessories.api;

import com.aetherteam.aether.compat.accessories.api.equip.EquipAction;
import com.aetherteam.aether.compat.accessories.api.slot.SlotEntryReference;
import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import com.aetherteam.aether.compat.accessories.api.slot.SlotTypeReference;
import com.aetherteam.aether.compat.accessories.impl.slot.SlotReferenceImpl;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.function.Predicate;

public interface AccessoriesCapability {
    static AccessoriesCapability get(LivingEntity entity) {
        if (entity == null) return null;
        return AetherAccessoryCapabilityHolder.get(entity);
    }

    static Optional<AccessoriesCapability> getOptionally(LivingEntity entity) {
        return Optional.ofNullable(get(entity));
    }

    LivingEntity entity();

    Map<String, AccessoriesContainer> getContainers();

    default AccessoriesContainer getContainer(SlotTypeReference reference) {
        return reference != null ? getContainers().get(reference.slotName()) : null;
    }

    default AccessoriesContainer getContainer(SlotType slotType) {
        return slotType != null ? getContainers().get(slotType.name()) : null;
    }

    /** Unique slot containers in their stable original query order. */
    default Collection<AccessoriesContainer> uniqueContainers() {
        return new LinkedHashSet<>(getContainers().values());
    }

    default SlotEntryReference getFirstEquipped(Item item) {
        return getFirstEquipped(stack -> stack.is(item));
    }

    default SlotEntryReference getFirstEquipped(Predicate<ItemStack> predicate) {
        Collection<AccessoriesContainer> containers = uniqueContainers();
        for (AccessoriesContainer container : containers) {
            for (int i = 0; i < container.getAccessories().getContainerSize(); i++) {
                ItemStack stack = container.getAccessories().getItem(i);
                if (!stack.isEmpty() && predicate.test(stack)) {
                    final int slotIndex = i;
                    final String sName = container.getSlotName();
                    SlotReference ref = new SlotReferenceImpl(entity(), sName, slotIndex,
                            () -> container.getAccessories().getItem(slotIndex),
                            s -> container.getAccessories().setItem(slotIndex, s));
                    return new SlotEntryReference(ref, stack);
                }
            }
        }
        return null;
    }

    default List<SlotEntryReference> getEquipped(Item item) {
        return getEquipped(stack -> stack.is(item));
    }

    default List<SlotEntryReference> getEquipped(Predicate<ItemStack> predicate) {
        List<SlotEntryReference> list = new ArrayList<>();
        Collection<AccessoriesContainer> containers = uniqueContainers();
        for (AccessoriesContainer container : containers) {
            for (int i = 0; i < container.getAccessories().getContainerSize(); i++) {
                ItemStack stack = container.getAccessories().getItem(i);
                if (!stack.isEmpty() && predicate.test(stack)) {
                    final int slotIndex = i;
                    final String sName = container.getSlotName();
                    SlotReference ref = new SlotReferenceImpl(entity(), sName, slotIndex,
                            () -> container.getAccessories().getItem(slotIndex),
                            s -> container.getAccessories().setItem(slotIndex, s));
                    list.add(new SlotEntryReference(ref, stack));
                }
            }
        }
        return list;
    }

    default List<SlotEntryReference> getAllEquipped() {
        return getEquipped(s -> true);
    }

    default List<SlotEntryReference> getAllEquipped(boolean includeCosmetics) {
        return getAllEquipped();
    }

    default Pair<SlotReference, EquipAction> canEquipAccessory(ItemStack stack, boolean checkEmpty) {
        return null;
    }

    void reset(boolean clear);
}