package com.awang.rpgcore.weapon;

public enum RpgWeaponType {
    NONE("None"),
    SWORD("Sword"),
    STAFF("Staff");

    private final String displayName;

    RpgWeaponType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
