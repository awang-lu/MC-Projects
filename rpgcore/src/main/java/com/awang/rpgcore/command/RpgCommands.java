package com.awang.rpgcore.command;

import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.leveling.LevelingResult;
import com.awang.rpgcore.leveling.LevelingService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class RpgCommands {
    private RpgCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rpg")
                .then(Commands.literal("level")
                        .executes(context -> showLevel(context.getSource())))
                .then(Commands.literal("addxp")
                        .requires(source -> source.permissions()
                                .hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS)))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(context -> addXp(
                                        context.getSource(),
                                        IntegerArgumentType.getInteger(context, "amount")
                                )))));
    }

    private static int showLevel(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        int requiredXp = LevelingService.requiredXpForLevel(data.level());

        source.sendSuccess(() -> Component.literal(
                "Level: " + data.level()
                        + " | XP: " + data.xp() + "/" + requiredXp
                        + " | Total XP: " + data.totalXp()
        ), false);

        return data.level();
    }

    private static int addXp(CommandSourceStack source, int amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        LevelingResult result = LevelingService.addXp(data, amount);

        source.sendSuccess(() -> Component.literal(LevelingService.feedbackText(result)), true);

        return data.level();
    }
}
