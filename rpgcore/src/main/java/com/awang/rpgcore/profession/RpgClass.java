package com.awang.rpgcore.profession;

import java.util.Arrays;

public enum RpgClass {
    NONE("none", "未选择", false),
    SWORDSMAN("swordsman", "剑士", true),
    MAGE("mage", "魔法师", true);

    private final String id;
    private final String displayName;
    private final boolean playable;

    RpgClass(String id, String displayName, boolean playable) {
        this.id = id;
        this.displayName = displayName;
        this.playable = playable;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isPlayable() {
        return playable;
    }

    public static RpgClass fromId(String id) {
        if (id == null) {
            return NONE;
        }

        return Arrays.stream(values())
                .filter(rpgClass -> rpgClass.id.equals(id))
                .findFirst()
                .orElse(NONE);
    }
}
