package com.aetherteam.aether.compat.accessories.api.slot;

import com.aetherteam.aether.compat.accessories.api.DropRule;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SlotType {
    private static final Map<String, SlotType> REGISTRY = new ConcurrentHashMap<>();

    private final String name;
    private int amount = 1;
    private final Set<EntityType<?>> validTypes = new HashSet<>();
    private final List<Identifier> predicates = new ArrayList<>();
    private boolean allowEquipFromUse = true;

    public SlotType(String name) {
        this.name = name;
    }

    public static SlotType getOrCreate(String name) {
        return REGISTRY.computeIfAbsent(name, SlotType::new);
    }

    public static Map<String, SlotType> getAll() {
        return Collections.unmodifiableMap(REGISTRY);
    }

    public String name() {
        return this.name;
    }

    public String translation() {
        return "accessories.slot." + this.name.replace(":", ".");
    }

    public Identifier icon() {
        return Identifier.fromNamespaceAndPath("accessories", "gui/slot/empty");
    }

    public int order() {
        return 0;
    }

    public int amount() {
        return this.amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public Set<EntityType<?>> getValidTypes() {
        return this.validTypes;
    }

    public List<Identifier> getPredicates() {
        return this.predicates;
    }

    public Set<Identifier> validators() {
        return new HashSet<>(this.predicates);
    }

    public DropRule dropRule() {
        return DropRule.DEFAULT;
    }

    public boolean allowEquipFromUse() {
        return this.allowEquipFromUse;
    }

    public void setAllowEquipFromUse(boolean allow) {
        this.allowEquipFromUse = allow;
    }

    public boolean isValid(ItemStack stack) {
        if (this.predicates.isEmpty()) return true;
        for (Identifier id : this.predicates) {
            SlotBasedPredicate predicate = SlotPredicateRegistry.get(id);
            if (predicate != null && predicate.isValid(stack)) {
                return true;
            }
        }
        return false;
    }
}
