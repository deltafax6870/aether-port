package com.aetherteam.aether.compat.accessories.client.gui;

import com.aetherteam.aether.compat.accessories.api.menu.AccessoriesBasedSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class ToggleButton extends Button {
    private boolean toggled = true;
    private final AccessoriesBasedSlot slot;

    public ToggleButton(int x, int y, int width, int height, Component message, AccessoriesBasedSlot slot) {
        super(x, y, width, height, message, btn -> {
            ToggleButton tb = (ToggleButton) btn;
            tb.toggled = !tb.toggled;
            if (tb.slot != null && tb.slot.accessoriesContainer != null) {
                tb.slot.accessoriesContainer.setRender(tb.slot.getSlotIndex(), tb.toggled);
            }
        }, DEFAULT_NARRATION);
        this.slot = slot;
    }

    public static ToggleButton ofSlot(int x, int y, int zIndex, AccessoriesBasedSlot slot) {
        return new ToggleButton(x, y, 7, 7, Component.empty(), slot);
    }

    public boolean toggled() {
        return this.toggled;
    }

    public ToggleButton toggled(boolean toggled) {
        this.toggled = toggled;
        return this;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
    }
}
