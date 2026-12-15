package com.aetherteam.aether.compat.accessories.api.events.extra;

import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import com.aetherteam.aether.compat.event.Event;
import com.aetherteam.aether.compat.event.EventFactory;
import com.aetherteam.aether.compat.util.TriState;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface AllowWalkingOnSnow {
    Event<AllowWalkingOnSnow> EVENT = EventFactory.createArrayBacked(AllowWalkingOnSnow.class, callbacks -> (stack, reference) -> {
        for (AllowWalkingOnSnow callback : callbacks) {
            TriState res = callback.allowWalkingOnSnow(stack, reference);
            if (res != TriState.DEFAULT) return res;
        }
        return TriState.DEFAULT;
    });

    TriState allowWalkingOnSnow(ItemStack stack, SlotReference reference);
}