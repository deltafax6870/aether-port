package com.aetherteam.aether.client.gui.component.inventory;

import com.aetherteam.aether.network.packet.serverbound.SunAltarUpdatePacket;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class SunAltarSlider extends AbstractSliderButton {
    private final int timeScale;

    public SunAltarSlider(int x, int y, int width, int height, Component title, double value, int timeScale) {
        super(x, y, width, height, title, value);
        this.timeScale = timeScale;
    }

    @Override
    protected void applyValue() {
        int time = (int) (this.value * this.timeScale);
        ClientPacketDistributor.sendToServer(new SunAltarUpdatePacket(time, this.timeScale));
    }

    @Override
    protected void updateMessage() {
    }
}
