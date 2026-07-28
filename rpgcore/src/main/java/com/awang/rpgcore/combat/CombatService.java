package com.awang.rpgcore.combat;

import com.awang.rpgcore.attributes.AttributeService;
import com.awang.rpgcore.attributes.RpgAttributes;
import com.awang.rpgcore.profession.RpgClass;
import com.awang.rpgcore.weapon.RpgWeaponRules;
import com.awang.rpgcore.weapon.RpgWeaponType;

public final class CombatService {
    private CombatService() {
    }

    public static double damageBonus(RpgClass rpgClass, RpgWeaponType weaponType, int level, boolean targetIsPlayer) {
        if (targetIsPlayer || !RpgWeaponRules.isCorrectWeapon(rpgClass, weaponType)) {
            return 0.0;
        }

        RpgAttributes attributes = AttributeService.calculate(rpgClass, level);
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> attributes.physicalAttack();
            case MAGE -> attributes.magicAttack();
            case NONE -> 0.0;
        };
    }

    public static float applyDamageBonus(float currentDamage, RpgClass rpgClass, RpgWeaponType weaponType, int level, boolean targetIsPlayer) {
        double bonus = damageBonus(rpgClass, weaponType, level, targetIsPlayer);
        return (float) Math.max(0.0, currentDamage + bonus);
    }
}
