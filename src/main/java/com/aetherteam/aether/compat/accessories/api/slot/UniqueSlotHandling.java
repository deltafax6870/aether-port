package com.aetherteam.aether.compat.accessories.api.slot;

import com.aetherteam.aether.compat.event.Event;
import com.aetherteam.aether.compat.event.EventFactory;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.Arrays;

public class UniqueSlotHandling {
    public static final Event<RegistrationCallback> EVENT = EventFactory.createArrayBacked(RegistrationCallback.class, callbacks -> factory -> {
        for (RegistrationCallback callback : callbacks) {
            callback.registerSlots(factory);
        }
    });

    @FunctionalInterface
    public interface RegistrationCallback {
        void registerSlots(UniqueSlotBuilderFactory factory);
    }

    @FunctionalInterface
    public interface UniqueSlotBuilderFactory {
        UniqueSlotBuilder create(Identifier location, int amount);
    }

    public static class UniqueSlotBuilder {
        private final Identifier location;
        private final int amount;
        private final SlotType slotType;

        public UniqueSlotBuilder(Identifier location, int amount) {
            this.location = location;
            this.amount = amount;
            this.slotType = SlotType.getOrCreate(location.toString());
            this.slotType.setAmount(amount);
        }

        public UniqueSlotBuilder slotPredicates(Identifier... predicates) {
            this.slotType.getPredicates().addAll(Arrays.asList(predicates));
            return this;
        }

        public UniqueSlotBuilder validTypes(EntityType<?>... types) {
            this.slotType.getValidTypes().addAll(Arrays.asList(types));
            return this;
        }

        public UniqueSlotBuilder allowEquipFromUse(boolean allow) {
            this.slotType.setAllowEquipFromUse(allow);
            return this;
        }

        public SlotTypeReference build() {
            return new SlotTypeReference(this.location);
        }
    }

    public static final UniqueSlotBuilderFactory DEFAULT_FACTORY = UniqueSlotBuilder::new;
}
