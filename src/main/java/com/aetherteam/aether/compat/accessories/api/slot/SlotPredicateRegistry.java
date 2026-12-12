package com.aetherteam.aether.compat.accessories.api.slot;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SlotPredicateRegistry {
    private static final Map<Identifier, SlotBasedPredicate> PREDICATES = new ConcurrentHashMap<>();

    public static void register(Identifier id, SlotBasedPredicate predicate) {
        PREDICATES.put(id, predicate);
    }

    public static SlotBasedPredicate get(Identifier id) {
        return PREDICATES.get(id);
    }

    public static SlotBasedPredicate getPredicate(Identifier id) {
        return PREDICATES.get(id);
    }

    public static Collection<SlotType> getValidSlotTypes(LivingEntity entity, ItemStack stack) {
        List<SlotType> valid = new ArrayList<>();
        for (SlotType slotType : SlotType.getAll().values()) {
            if (slotType.isValid(stack)) {
                valid.add(slotType);
            }
        }
        return valid;
    }
}
