package com.aetherteam.aether.compat.accessories.api.events;

import com.aetherteam.aether.compat.accessories.api.AccessoriesCapability;
import com.aetherteam.aether.compat.event.Event;
import com.aetherteam.aether.compat.event.EventFactory;
import com.aetherteam.aether.compat.util.TriState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@FunctionalInterface
public interface OnDeathCallback {
    Event<OnDeathCallback> EVENT = EventFactory.createArrayBacked(OnDeathCallback.class, callbacks -> (currentState, entity, capability, damageSource, droppedStacks) -> {
        TriState result = currentState;
        for (OnDeathCallback callback : callbacks) {
            result = callback.shouldDrop(result, entity, capability, damageSource, droppedStacks);
        }
        return result;
    });

    TriState shouldDrop(TriState currentState, LivingEntity entity, AccessoriesCapability capability, DamageSource damageSource, List<ItemStack> droppedStacks);
}