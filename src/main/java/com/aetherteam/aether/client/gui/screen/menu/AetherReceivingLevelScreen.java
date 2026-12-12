package com.aetherteam.aether.client.gui.screen.menu;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.block.AetherBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class AetherReceivingLevelScreen extends LevelLoadingScreen {
    private boolean isInAetherPortal;
    private float portalIntensity;
    private float oPortalIntensity;
    private TextureAtlasSprite cachedAetherPortalSprite;

    public AetherReceivingLevelScreen(LevelLoadTracker levelLoadTracker, Reason reason) {
        super(levelLoadTracker, reason);
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.portalProcess != null && Minecraft.getInstance().player.portalProcess.isSamePortal(AetherBlocks.AETHER_PORTAL.get())) {
            var data = Minecraft.getInstance().player.getData(AetherDataAttachments.AETHER_PLAYER);
            this.isInAetherPortal = true;
            this.portalIntensity = data.getPortalIntensity();
            this.oPortalIntensity = data.getOldPortalIntensity();
        }
    }

    private TextureAtlasSprite getAetherPortalSprite() {
        if (this.cachedAetherPortalSprite != null) {
            return this.cachedAetherPortalSprite;
        }
        var mc = Minecraft.getInstance();
        if (mc.getModelManager() != null && mc.getModelManager().getBlockStateModelSet() != null) {
            var mat = mc.getModelManager().getBlockStateModelSet().getParticleMaterial(AetherBlocks.AETHER_PORTAL.get().defaultBlockState());
            if (mat != null) {
                this.cachedAetherPortalSprite = mat.sprite();
            }
        }
        return this.cachedAetherPortalSprite;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.isInAetherPortal) {
            TextureAtlasSprite sprite = this.getAetherPortalSprite();
            if (sprite != null) {
                guiGraphics.blitSprite(RenderPipelines.GUI_OPAQUE_TEXTURED_BACKGROUND, sprite, 0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight());
                return;
            }
        }
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (Minecraft.getInstance().player != null && this.isInAetherPortal) {
            var data = Minecraft.getInstance().player.getData(AetherDataAttachments.AETHER_PLAYER);
            data.portalIntensity = this.portalIntensity;
            data.oPortalIntensity = this.oPortalIntensity;
        }
        super.onClose();
    }
}
