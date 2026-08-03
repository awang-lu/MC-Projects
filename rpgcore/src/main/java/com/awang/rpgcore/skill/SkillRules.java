package com.awang.rpgcore.skill;

import com.awang.rpgcore.profession.RpgClass;
import com.awang.rpgcore.weapon.RpgWeaponType;

public final class SkillRules {
    public static final String ARCANE_BOLT_ID = "arcane_bolt";
    public static final int ARCANE_BOLT_MANA_COST = 20;
    public static final int ARCANE_BOLT_COOLDOWN_TICKS = 40;
    public static final double ARCANE_BOLT_RANGE = 12.0;
    public static final double ARCANE_BOLT_MIN_DOT = 0.9659; // cos(15 degrees)
    public static final double ARCANE_BOLT_BASE_DAMAGE = 4.0;

    private SkillRules() {
    }

    public static SkillCastResult checkPreconditions(RpgClass rpgClass, RpgWeaponType weaponType,
                                                      boolean onCooldown, int currentMana) {
        RpgClass safeClass = rpgClass == null ? RpgClass.NONE : rpgClass;

        if (safeClass != RpgClass.MAGE) {
            return SkillCastResult.WRONG_CLASS;
        }

        if (weaponType != RpgWeaponType.STAFF) {
            return SkillCastResult.WRONG_WEAPON;
        }

        if (onCooldown) {
            return SkillCastResult.COOLDOWN;
        }

        if (currentMana < ARCANE_BOLT_MANA_COST) {
            return SkillCastResult.NOT_ENOUGH_MANA;
        }

        return SkillCastResult.SUCCESS;
    }

    public static SkillCastResult checkTarget(boolean hasTarget) {
        return hasTarget ? SkillCastResult.SUCCESS : SkillCastResult.NO_TARGET;
    }
}
