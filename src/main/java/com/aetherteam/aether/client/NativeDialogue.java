package com.aetherteam.aether.client;

import com.aetherteam.aether.entity.monster.dungeon.boss.ValkyrieQueen;
import com.aetherteam.aether.client.gui.screen.ValkyrieQueenDialogueScreen;
import net.minecraft.client.Minecraft;

/** Client dialogue construction isolated from common entity verification. */
public final class NativeDialogue {
    private NativeDialogue() {}
    public static void open(ValkyrieQueen queen) {
        Minecraft.getInstance().setScreen(new ValkyrieQueenDialogueScreen(queen));
    }
}
