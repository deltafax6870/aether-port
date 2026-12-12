package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.client.gui.screen.menu.CustomPosition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.SplashRenderer;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SplashRenderer.class)
public class SplashRendererMixin {
    @WrapOperation(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/client/gui/Font;F)V", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2f;translate(FF)Lorg/joml/Matrix3x2f;"))
    private Matrix3x2f extractRenderState(Matrix3x2f instance, float x, float y, Operation<Matrix3x2f> original) {
        SplashRenderer renderer = (SplashRenderer) (Object) this;
        if (renderer instanceof CustomPosition customPosition) {
            return original.call(instance, customPosition.getXOffset(x), customPosition.getYOffset(y));
        } else {
            return original.call(instance, x, y);
        }
    }
}
