package com.aetherteam.aether.client.gui.screen.menu.splash;

import net.minecraft.util.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;

public class AetherSplashRenderer extends SplashRenderer {
    private final boolean alignedLeft;
    private final Component splash;

    public AetherSplashRenderer(boolean alignedLeft, Component splash) {
        super(splash);
        this.alignedLeft = alignedLeft;
        this.splash = splash;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int screenWidth, Font font, float partialTicks) {
        int width = font.width(this.splash);
        var textRenderer = guiGraphics.textRenderer();
        float f = 1.8F - Mth.abs(Mth.sin((float) (Util.getMillis() % 1000L) / 1000.0F * Mth.TWO_PI) * 0.1F);
        float scale = f * 100.0F / (float) (width + 32);

        float splashX = this.alignedLeft ? 205.0F : (screenWidth / 2.0F) + (165.0F / 2.0F);
        float splashY = this.alignedLeft ? 57.0F : 68.0F;

        Matrix3x2f pose = new Matrix3x2f(textRenderer.defaultParameters().pose())
                .translate(splashX, splashY)
                .rotate(-0.34906584F)
                .scale(scale);

        var params = textRenderer.defaultParameters().withOpacity(partialTicks).withPose(pose);
        textRenderer.accept(TextAlignment.LEFT, -width / 2, -8, params, this.splash);
    }
}
