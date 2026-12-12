package com.aetherteam.aether.world;

import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.Set;

/**
 * Wrapper for GameRules to override some gamerules in the Aether.
 * Any gamerules in the blacklist will always return false in an Aether dimension.
 */
public class WrappedGameRules extends GameRules {
    private final GameRules gameRules;
    private final Set<GameRule<Boolean>> blacklist;

    public WrappedGameRules(GameRules gameRules, Set<GameRule<Boolean>> keys) {
        super(FeatureFlagSet.of());
        this.gameRules = gameRules;
        this.blacklist = keys;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(GameRule<T> rule) {
        if (this.blacklist.contains(rule)) {
            return (T) Boolean.FALSE;
        }
        return this.gameRules.get(rule);
    }
}
