package com.awang.rpgcore.attributes;

import com.awang.rpgcore.profession.RpgClass;

public final class AttributeService {
    private AttributeService() {
    }

    public static RpgAttributes calculate(RpgClass rpgClass, int level) {
        int safeLevel = Math.max(1, level);
        RpgClass safeClass = rpgClass == null ? RpgClass.NONE : rpgClass;

        int strength = switch (safeClass) {
            case SWORDSMAN -> 5 + (safeLevel - 1) * 3;
            case MAGE, NONE -> 0;
        };

        int intelligence = switch (safeClass) {
            case MAGE -> 5 + (safeLevel - 1) * 3;
            case SWORDSMAN, NONE -> 0;
        };

        int vitality = switch (safeClass) {
            case SWORDSMAN -> 4 + (safeLevel - 1) * 2;
            case MAGE -> 2 + (safeLevel - 1);
            case NONE -> 0;
        };

        double maxHealth = 20.0 + vitality * 2.0;
        double physicalAttack = strength * 0.5;
        double magicAttack = intelligence * 0.5;

        return new RpgAttributes(strength, intelligence, vitality, maxHealth, physicalAttack, magicAttack);
    }
}
