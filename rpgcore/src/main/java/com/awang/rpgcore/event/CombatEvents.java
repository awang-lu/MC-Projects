package com.awang.rpgcore.event;

import com.awang.rpgcore.combat.CombatService;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.weapon.RpgWeaponService;
import com.awang.rpgcore.weapon.RpgWeaponType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

public final class CombatEvents {
    private CombatEvents() {
    }

    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        boolean targetIsPlayer = event.getEntity() instanceof Player;
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        RpgWeaponType weaponType = RpgWeaponService.weaponTypeFor(player.getMainHandItem());

        float newDamage = CombatService.applyDamageBonus(
                event.getNewDamage(),
                data.rpgClass(),
                weaponType,
                data.level(),
                targetIsPlayer
        );

        event.setNewDamage(newDamage);
    }
}
