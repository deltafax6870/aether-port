package com.aetherteam.aether.compat.accessories.api.attributes;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.*;

public class AccessoryAttributeBuilder {
    private final Map<Holder<Attribute>, List<AttributeModifier>> modifiers = new HashMap<>();

    public AccessoryAttributeBuilder addExclusive(Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        return this.addExclusive(attribute, new AttributeModifier(id, amount, operation));
    }

    public AccessoryAttributeBuilder addStackable(Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        return this.addStackable(attribute, new AttributeModifier(id, amount, operation));
    }

    public AccessoryAttributeBuilder addExclusive(Holder<Attribute> attribute, AttributeModifier modifier) {
        this.modifiers.computeIfAbsent(attribute, k -> new ArrayList<>()).add(modifier);
        return this;
    }

    public AccessoryAttributeBuilder addStackable(Holder<Attribute> attribute, AttributeModifier modifier) {
        this.modifiers.computeIfAbsent(attribute, k -> new ArrayList<>()).add(modifier);
        return this;
    }

    public AccessoryAttributeBuilder add(Holder<Attribute> attribute, AttributeModifier modifier) {
        return this.addStackable(attribute, modifier);
    }

    public AccessoryAttributeBuilder add(Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        return this.addStackable(attribute, id, amount, operation);
    }

    public Map<Holder<Attribute>, List<AttributeModifier>> getModifiers() {
        return Collections.unmodifiableMap(this.modifiers);
    }
}
