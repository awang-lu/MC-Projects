package com.awang.rpgcore.weapon;

import com.awang.rpgcore.profession.RpgClass;

public final class RpgWeaponRules {
    private RpgWeaponRules() {
    }

    public static RpgWeaponType requiredWeaponFor(RpgClass rpgClass) {
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> RpgWeaponType.SWORD;
            case MAGE -> RpgWeaponType.STAFF;
            case NONE -> RpgWeaponType.NONE;
        };
    }

    public static boolean isCorrectWeapon(RpgClass rpgClass, RpgWeaponType weaponType) {
        RpgWeaponType safeWeaponType = weaponType == null ? RpgWeaponType.NONE : weaponType;
        RpgWeaponType requiredWeapon = requiredWeaponFor(rpgClass);
        return requiredWeapon != RpgWeaponType.NONE && requiredWeapon == safeWeaponType;
    }
}
