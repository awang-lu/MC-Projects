package com.awang.rpgcore.attributes;

import com.awang.rpgcore.RPGCore;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class RpgPlayerAttributeApplier {
    private static final Identifier MAX_HEALTH_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(RPGCore.MOD_ID, "rpg_max_health");

    private RpgPlayerAttributeApplier() {
    }

    public static void applyMaxHealth(ServerPlayer player) {
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        RpgAttributes attributes = AttributeService.calculate(data.rpgClass(), data.level());
        double amount = RpgHealthService.maxHealthModifierAmount(attributes.maxHealth());

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
        if (amount != 0.0) {
            maxHealth.addOrUpdateTransientModifier(new AttributeModifier(
                    MAX_HEALTH_MODIFIER_ID,
                    amount,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applyMaxHealth(player);
        }
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applyMaxHealth(player);
        }
    }
}
