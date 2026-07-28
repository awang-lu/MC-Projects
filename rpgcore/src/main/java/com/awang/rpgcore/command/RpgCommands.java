package com.awang.rpgcore.command;

import com.awang.rpgcore.attributes.AttributeService;
import com.awang.rpgcore.attributes.RpgAttributes;
import com.awang.rpgcore.attributes.RpgPlayerAttributeApplier;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.leveling.LevelingResult;
import com.awang.rpgcore.leveling.LevelingService;
import com.awang.rpgcore.profession.RpgClass;
import com.awang.rpgcore.weapon.RpgWeaponRules;
import com.awang.rpgcore.weapon.RpgWeaponService;
import com.awang.rpgcore.weapon.RpgWeaponType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class RpgCommands {
    private RpgCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rpg")
                .then(Commands.literal("level")
                        .executes(context -> showLevel(context.getSource())))
                .then(Commands.literal("stats")
                        .executes(context -> showStats(context.getSource())))
                .then(Commands.literal("class")
                        .executes(context -> showClass(context.getSource()))
                        .then(Commands.literal("choose")
                                .then(Commands.literal("swordsman")
                                        .executes(context -> chooseClass(context.getSource(), RpgClass.SWORDSMAN)))
                                .then(Commands.literal("mage")
                                        .executes(context -> chooseClass(context.getSource(), RpgClass.MAGE)))))
                .then(Commands.literal("weapon")
                        .executes(context -> showWeapon(context.getSource()))
                        .then(Commands.literal("give")
                                .executes(context -> giveClassWeapon(context.getSource()))))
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

    private static int showStats(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        RpgAttributes attributes = AttributeService.calculate(data.rpgClass(), data.level());
        int requiredXp = LevelingService.requiredXpForLevel(data.level());
        RpgWeaponType heldWeaponType = RpgWeaponService.weaponTypeFor(player.getMainHandItem());
        boolean correctWeapon = RpgWeaponRules.isCorrectWeapon(data.rpgClass(), heldWeaponType);

        source.sendSuccess(() -> Component.literal(
                "Class: " + data.rpgClass().displayName()
                        + " | Level: " + data.level()
                        + " | XP: " + data.xp() + "/" + requiredXp
                        + " | STR: " + attributes.strength()
                        + " | INT: " + attributes.intelligence()
                        + " | VIT: " + attributes.vitality()
                        + " | Max Health: " + formatStat(attributes.maxHealth())
                        + " | Physical Attack: " + formatStat(attributes.physicalAttack())
                        + " | Magic Attack: " + formatStat(attributes.magicAttack())
                        + " | Held Weapon: " + heldWeaponType.displayName()
                        + " | Correct Weapon: " + (correctWeapon ? "yes" : "no")
        ), false);

        return data.level();
    }

    private static int showClass(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);

        if (data.rpgClass() == RpgClass.NONE) {
            source.sendSuccess(() -> Component.literal(
                    "Class: None | Choose with /rpg class choose swordsman or /rpg class choose mage"
            ), false);
        } else {
            source.sendSuccess(() -> Component.literal("Class: " + data.rpgClass().displayName()), false);
        }

        return data.rpgClass().ordinal();
    }

    private static int chooseClass(CommandSourceStack source, RpgClass rpgClass) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);

        if (!rpgClass.isPlayable()) {
            source.sendFailure(Component.literal("Class is not playable: " + rpgClass.displayName()));
            return 0;
        }

        if (data.rpgClass() != RpgClass.NONE) {
            source.sendFailure(Component.literal(
                    "Class already selected: " + data.rpgClass().displayName()
                            + ". Phase 2 does not support changing classes."
            ));
            return 0;
        }

        data.setRpgClass(rpgClass);
        RpgPlayerAttributeApplier.applyMaxHealth(player);
        source.sendSuccess(() -> Component.literal("Selected class: " + rpgClass.displayName()), true);
        return 1;
    }

    private static int showWeapon(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        String weaponName = RpgWeaponService.starterWeaponNameFor(data.rpgClass());

        if (data.rpgClass() == RpgClass.NONE) {
            source.sendFailure(Component.literal("Choose a class before requesting a class weapon."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
                "Class Weapon: " + weaponName + " | Get one with /rpg weapon give"
        ), false);
        return 1;
    }

    private static int giveClassWeapon(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        ItemStack weapon = RpgWeaponService.starterWeaponFor(data.rpgClass());

        if (weapon.isEmpty()) {
            source.sendFailure(Component.literal("Choose a class before requesting a class weapon."));
            return 0;
        }

        if (!player.addItem(weapon)) {
            player.drop(weapon, false);
        }

        source.sendSuccess(() -> Component.literal(
                "Received class weapon: " + RpgWeaponService.starterWeaponNameFor(data.rpgClass())
        ), false);
        return 1;
    }

    private static String formatStat(double value) {
        if (value == Math.rint(value)) {
            return Integer.toString((int) value);
        }

        return Double.toString(value);
    }

    private static int addXp(CommandSourceStack source, int amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        LevelingResult result = LevelingService.addXp(data, amount);

        if (result.leveledUp()) {
            RpgPlayerAttributeApplier.applyMaxHealth(player);
        }

        source.sendSuccess(() -> Component.literal(LevelingService.feedbackText(result)), true);

        return data.level();
    }
}
