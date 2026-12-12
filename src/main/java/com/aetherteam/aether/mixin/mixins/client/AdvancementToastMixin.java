package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.api.AetherAdvancementSoundOverrides;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AdvancementToast.class)
public class AdvancementToastMixin {
    @Final
    @Shadow
    private AdvancementHolder advancement;
    @Shadow
    private boolean playedSound;

    /**
     * Plays the Aether's advancement sounds when the player gets an Aether advancement.
     *
     * @param guiGraphics          The {@link GuiGraphicsExtractor} for rendering.
     * @param timeSinceLastVisible The {@link Long} time since the toast was last visible.
     * @param cir                  The {@link net.minecraft.client.gui.components.toasts.Toast.Visibility} {@link CallbackInfoReturnable} used for the method's return value.
     */
    @Inject(at = @At(value = "FIELD", target = "net/minecraft/client/gui/components/toasts/AdvancementToast.playedSound:Z"), method = "update(Lnet/minecraft/client/gui/components/toasts/ToastManager;J)V")
    private void render(ToastManager toastManager, long visibilityTime, CallbackInfo ci) {
        if (!this.playedSound) { // Checks if a sound hasn't been played yet.
            if (this.advancement != null) {
                SoundEvent soundOverride = AetherAdvancementSoundOverrides.retrieveOverride(this.advancement);
                if (soundOverride != null) {
                    if (soundOverride != SoundEvents.EMPTY) {
                        toastManager.getMinecraft().getSoundManager().play(SimpleSoundInstance.forMusic(soundOverride));
                    }
                    this.playedSound = true;
                }
            }
        }
    }
}
