package com.aetherteam.aether.compat.accessories.api;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

public record SoundEventData(Holder<SoundEvent> sound, float volume, float pitch) {
    public Holder<SoundEvent> event() {
        return this.sound;
    }
}