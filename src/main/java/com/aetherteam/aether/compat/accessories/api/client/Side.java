package com.aetherteam.aether.compat.accessories.api.client;

import net.minecraft.core.Direction;

public enum Side {
    BOTTOM(Direction.DOWN),
    TOP(Direction.UP),
    BACK(Direction.NORTH),
    FRONT(Direction.SOUTH),
    LEFT(Direction.WEST),
    RIGHT(Direction.EAST);

    public final Direction direction;

    Side(Direction direction) {
        this.direction = direction;
    }
}
