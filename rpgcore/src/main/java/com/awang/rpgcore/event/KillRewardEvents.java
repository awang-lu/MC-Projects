package com.awang.rpgcore.event;

import com.awang.rpgcore.attributes.RpgPlayerAttributeApplier;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.leveling.LevelingResult;
import com.awang.rpgcore.leveling.LevelingService;
import com.awang.rpgcore.mana.ManaService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public final class KillRewardEvents {
    private static final int HOSTILE_MOB_XP_REWARD = 10;

    private KillRewardEvents() {
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        LivingEntity defeated = event.getEntity();
        if (defeated instanceof Player) {
            return;
        }

        if (!(defeated instanceof Enemy)) {
            return;
        }

        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        LevelingResult result = LevelingService.addXp(data, HOSTILE_MOB_XP_REWARD);
        if (result.leveledUp()) {
            ManaService.refill(data, data.rpgClass(), data.level());
            RpgPlayerAttributeApplier.applyMaxHealth(player);
        }
        player.sendSystemMessage(Component.literal(LevelingService.feedbackText(result)));
    }
}
