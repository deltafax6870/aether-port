package com.aetherteam.aether.command;

import com.aetherteam.aether.attachment.AetherTimeAttachment;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClock;

/**
 * [CODE COPY] - {@link net.minecraft.server.commands.TimeCommand}.
 */
public class AetherTimeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("aether")
                .then(Commands.literal("time").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("set")
                                .then(Commands.literal("day").executes((context) -> setTime(context.getSource(), 1000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.literal("noon").executes((context) -> setTime(context.getSource(), 6000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.literal("night").executes((context) -> setTime(context.getSource(), 13000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.literal("midnight").executes((context) -> setTime(context.getSource(), 18000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.argument("time", TimeArgument.time()).executes((context) -> setTime(context.getSource(), IntegerArgumentType.getInteger(context, "time"))))
                        ).then(Commands.literal("add")
                                .then(Commands.argument("time", TimeArgument.time()).executes((context) -> addTime(context.getSource(), IntegerArgumentType.getInteger(context, "time"))))
                        ).then(Commands.literal("query")
                                .then(Commands.literal("daytime").executes((context) -> queryTime(context.getSource(), (int) getClockTime(context.getSource().getLevel()))))
                                .then(Commands.literal("day").executes((context) -> queryTime(context.getSource(), (int) (getClockTime(context.getSource().getLevel()) / (AetherTimeAttachment.getTicksPerDay()) % (long) Integer.MAX_VALUE))))
                        )
                )
        );
    }

    /**
     * Returns the day time (time wrapped within a day)
     */
    private static long getClockTime(ServerLevel level) {
        return level.getDefaultClockTime();
    }

    private static Holder<WorldClock> getClock(ServerLevel level) {
        return level.dimensionType().defaultClock().orElse(null);
    }

    private static int queryTime(CommandSourceStack source, int time) {
        source.sendSuccess(() -> Component.translatable("commands.time.query", time), false);
        return time;
    }

    private static int setTime(CommandSourceStack source, int time) {
        ServerLevel level = source.getLevel();
        Holder<WorldClock> clock = getClock(level);
        if (clock != null) {
            level.clockManager().setTotalTicks(clock, (long) time);
        }
        source.sendSuccess(() -> Component.translatable("commands.time.set", time), true);
        return (int) getClockTime(source.getLevel());
    }

    private static int addTime(CommandSourceStack source, int amount) {
        ServerLevel level = source.getLevel();
        Holder<WorldClock> clock = getClock(level);
        if (clock != null) {
            level.clockManager().addTicks(clock, amount);
        }
        int i = (int) getClockTime(source.getLevel());
        source.sendSuccess(() -> Component.translatable("commands.time.set", i), true);
        return i;
    }
}
