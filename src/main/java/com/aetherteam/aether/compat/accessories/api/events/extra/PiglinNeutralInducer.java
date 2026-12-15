package com.aetherteam.aether.compat.accessories.api.events.extra;

import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import com.aetherteam.aether.compat.event.Event;
import com.aetherteam.aether.compat.event.EventFactory;
import com.aetherteam.aether.compat.util.TriState;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface PiglinNeutralInducer {
    Event<PiglinNeutralInducer> EVENT = EventFactory.createArrayBacked(PiglinNeutralInducer.class, callbacks -> (stack, reference) -> {
        for (PiglinNeutralInducer callback : callbacks) {
            TriState res = callback.makePiglinsNeutral(stack, reference);
            if (res != TriState.DEFAULT) return res;
        }
        return TriState.DEFAULT;
    });

    TriState makePiglinsNeutral(ItemStack stack, SlotReference reference);
}