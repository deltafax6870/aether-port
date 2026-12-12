package com.aetherteam.aether.mixin.mixins.common;

import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Shadow
    public abstract Holder<DimensionType> dimensionTypeRegistration();

    @Inject(method = "canHaveWeather", at = @At("HEAD"), cancellable = true)
    private void aether$canHaveWeather(CallbackInfoReturnable<Boolean> cir) {
        if (this.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void aether$getRainLevel(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (this.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void aether$getThunderLevel(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (this.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "setRainLevel", at = @At("HEAD"), cancellable = true)
    private void aether$setRainLevel(float rainLevel, CallbackInfo ci) {
        if (this.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            ci.cancel();
        }
    }

    @Inject(method = "setThunderLevel", at = @At("HEAD"), cancellable = true)
    private void aether$setThunderLevel(float thunderLevel, CallbackInfo ci) {
        if (this.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            ci.cancel();
        }
    }
}

