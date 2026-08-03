package com.awang.rpgcore.command;

import com.awang.rpgcore.attributes.AttributeService;
import com.awang.rpgcore.attributes.RpgAttributes;
import com.awang.rpgcore.attributes.RpgPlayerAttributeApplier;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.leveling.LevelingResult;
import com.awang.rpgcore.leveling.LevelingService;
import com.awang.rpgcore.mana.ManaService;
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
                .then(Commands.literal("mana")
                        .executes(context -> showMana(context.getSource())))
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
                "等级: " + data.level()
                        + " | 经验: " + data.xp() + "/" + requiredXp
                        + " | 总经验: " + data.totalXp()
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
        int maxMana = ManaService.maxMana(data.rpgClass(), data.level());

        source.sendSuccess(() -> Component.literal(
                "职业: " + data.rpgClass().displayName()
                        + " | 等级: " + data.level()
                        + " | 经验: " + data.xp() + "/" + requiredXp
                        + " | 力量(STR): " + attributes.strength()
                        + " | 智力(INT): " + attributes.intelligence()
                        + " | 体力(VIT): " + attributes.vitality()
                        + " | 最大生命值: " + formatStat(attributes.maxHealth())
                        + " | 物理攻击: " + formatStat(attributes.physicalAttack())
                        + " | 魔法攻击: " + formatStat(attributes.magicAttack())
                        + " | 法力: " + data.currentMana() + "/" + maxMana
                        + " | 手持武器: " + heldWeaponType.displayName()
                        + " | 职业武器匹配: " + (correctWeapon ? "是" : "否")
        ), false);

        return data.level();
    }

    private static int showClass(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);

        if (data.rpgClass() == RpgClass.NONE) {
            source.sendSuccess(() -> Component.literal(
                    "职业: 未选择 | 使用 /rpg class choose swordsman 或 /rpg class choose mage 选择职业"
            ), false);
        } else {
            source.sendSuccess(() -> Component.literal("职业: " + data.rpgClass().displayName()), false);
        }

        return data.rpgClass().ordinal();
    }

    private static int chooseClass(CommandSourceStack source, RpgClass rpgClass) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);

        if (!rpgClass.isPlayable()) {
            source.sendFailure(Component.literal("该职业不可选择: " + rpgClass.displayName()));
            return 0;
        }

        if (data.rpgClass() != RpgClass.NONE) {
            source.sendFailure(Component.literal(
                    "已经选择职业: " + data.rpgClass().displayName()
                            + "。当前阶段暂不支持更换职业。"
            ));
            return 0;
        }

        data.setRpgClass(rpgClass);
        ManaService.refill(data, rpgClass, data.level());
        RpgPlayerAttributeApplier.applyMaxHealth(player);
        source.sendSuccess(() -> Component.literal("已选择职业: " + rpgClass.displayName()), true);
        return 1;
    }

    private static int showMana(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        int maxMana = ManaService.maxMana(data.rpgClass(), data.level());

        source.sendSuccess(() -> Component.literal(
                "法力: " + data.currentMana() + "/" + maxMana
        ), false);

        return data.currentMana();
    }

    private static int showWeapon(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        String weaponName = RpgWeaponService.starterWeaponNameFor(data.rpgClass());

        if (data.rpgClass() == RpgClass.NONE) {
            source.sendFailure(Component.literal("请先选择职业，再领取职业武器。"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
                "职业武器: " + weaponName + " | 使用 /rpg weapon give 领取"
        ), false);
        return 1;
    }

    private static int giveClassWeapon(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        ItemStack weapon = RpgWeaponService.starterWeaponFor(data.rpgClass());

        if (weapon.isEmpty()) {
            source.sendFailure(Component.literal("请先选择职业，再领取职业武器。"));
            return 0;
        }

        if (!player.addItem(weapon)) {
            player.drop(weapon, false);
        }

        source.sendSuccess(() -> Component.literal(
                "获得职业武器: " + RpgWeaponService.starterWeaponNameFor(data.rpgClass())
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
            ManaService.refill(data, data.rpgClass(), data.level());
            RpgPlayerAttributeApplier.applyMaxHealth(player);
        }

        source.sendSuccess(() -> Component.literal(LevelingService.feedbackText(result)), true);

        return data.level();
    }
}
