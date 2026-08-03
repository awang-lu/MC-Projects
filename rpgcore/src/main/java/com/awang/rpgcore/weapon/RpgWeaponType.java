package com.awang.rpgcore.weapon;

public enum RpgWeaponType {
    NONE("无"),
    SWORD("剑"),
    STAFF("法杖");

    private final String displayName;

    RpgWeaponType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
