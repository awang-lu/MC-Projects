package com.awang.rpgcore.event;

import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.mana.ManaService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ManaEvents {
    private static final int REGEN_INTERVAL_TICKS = 20;
    private static final int REGEN_AMOUNT = 1;

    private ManaEvents() {
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
            ManaService.initializeIfNeeded(data, data.rpgClass(), data.level());
            ManaService.clamp(data, data.rpgClass(), data.level());
        }
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
            ManaService.refill(data, data.rpgClass(), data.level());
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.level().isClientSide()) {
            return;
        }

        long gameTime = player.level().getGameTime();
        if (gameTime % REGEN_INTERVAL_TICKS != 0) {
            return;
        }

        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        ManaService.regenerate(data, data.rpgClass(), data.level(), REGEN_AMOUNT);
    }
}
