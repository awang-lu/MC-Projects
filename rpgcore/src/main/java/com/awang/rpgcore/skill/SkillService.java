package com.awang.rpgcore.skill;

import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.mana.ManaService;
import com.awang.rpgcore.weapon.RpgWeaponService;
import com.awang.rpgcore.weapon.RpgWeaponType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public final class SkillService {
    private SkillService() {
    }

    public static void castArcaneBolt(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        PlayerRpgData data = serverPlayer.getData(ModAttachments.PLAYER_RPG_DATA);
        ItemStack mainHandItem = serverPlayer.getMainHandItem();
        RpgWeaponType weaponType = RpgWeaponService.weaponTypeFor(mainHandItem);
        boolean onCooldown = serverPlayer.getCooldowns().isOnCooldown(mainHandItem);

        SkillCastResult precondition = SkillRules.checkPreconditions(
                data.rpgClass(), weaponType, onCooldown, data.currentMana());

        if (precondition != SkillCastResult.SUCCESS) {
            showFailure(serverPlayer, precondition);
            return;
        }

        LivingEntity target = findTarget(serverPlayer);
        SkillCastResult targetResult = SkillRules.checkTarget(target != null);

        if (targetResult != SkillCastResult.SUCCESS) {
            showFailure(serverPlayer, targetResult);
            return;
        }

        // Consume mana and cooldown
        ManaService.spend(data, SkillRules.ARCANE_BOLT_MANA_COST);
        serverPlayer.getCooldowns().addCooldown(mainHandItem, SkillRules.ARCANE_BOLT_COOLDOWN_TICKS);

        // Deal damage using player-attack source (preserves kill XP attribution).
        // Entity.hurt is deprecated in 1.21.11; server-side logic must use hurtServer.
        float baseDamage = (float) SkillRules.ARCANE_BOLT_BASE_DAMAGE;
        ServerLevel serverLevel = (ServerLevel) serverPlayer.level();
        target.hurtServer(serverLevel, serverPlayer.damageSources().playerAttack(serverPlayer), baseDamage);

        // Success feedback
        int maxMana = ManaService.maxMana(data.rpgClass(), data.level());
        serverPlayer.displayClientMessage(Component.literal(
                "奥术飞弹 | 法力: " + data.currentMana() + "/" + maxMana), true);

        // Sound and particles
        serverLevel.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0f, 1.5f);

        Vec3 targetPos = target.position();
        serverLevel.sendParticles(ParticleTypes.ENCHANT,
                targetPos.x, targetPos.y + target.getBbHeight() * 0.5, targetPos.z,
                10, 0.3, 0.3, 0.3, 0.05);
    }

    private static void showFailure(ServerPlayer player, SkillCastResult result) {
        String message = switch (result) {
            case WRONG_CLASS -> "只有魔法师可以使用奥术飞弹。";
            case WRONG_WEAPON -> "需要主手装备学徒法杖。";
            case COOLDOWN -> "技能正在冷却中。";
            case NOT_ENOUGH_MANA -> "法力不足，无法施放奥术飞弹。";
            case NO_TARGET -> "前方没有可攻击的目标。";
            default -> "";
        };

        if (!message.isEmpty()) {
            player.displayClientMessage(Component.literal(message), true);
        }
    }

    private static LivingEntity findTarget(ServerPlayer player) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle().normalize();
        double range = SkillRules.ARCANE_BOLT_RANGE;
        double maxDistSq = range * range;

        // Coarse candidate box: anything farther than range from the player cannot qualify.
        AABB searchBox = player.getBoundingBox().inflate(range);
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(
                LivingEntity.class, searchBox,
                entity -> entity.isAlive()
                        && !(entity instanceof Player)
                        && entity instanceof Enemy);

        LivingEntity bestTarget = null;
        double bestDistSq = Double.MAX_VALUE;

        for (LivingEntity candidate : candidates) {
            Vec3 targetCenter = candidate.getBoundingBox().getCenter();
            Vec3 dirToTarget = targetCenter.subtract(eyePos).normalize();

            double dot = lookVec.dot(dirToTarget);
            if (dot < SkillRules.ARCANE_BOLT_MIN_DOT) {
                continue;
            }

            if (!player.hasLineOfSight(candidate)) {
                continue;
            }

            // Distance is measured from the player's eye position to the target's
            // bounding-box center, per the Phase 4 design (must be within 12 blocks).
            double distSq = eyePos.distanceToSqr(targetCenter);
            if (distSq > maxDistSq) {
                continue;
            }

            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestTarget = candidate;
            }
        }

        return bestTarget;
    }
}
