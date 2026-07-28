package com.awang.rpgcore.attributes;

public final class RpgHealthService {
    public static final double VANILLA_PLAYER_MAX_HEALTH = 20.0;

    private RpgHealthService() {
    }

    public static double maxHealthModifierAmount(double calculatedMaxHealth) {
        return Math.max(VANILLA_PLAYER_MAX_HEALTH, calculatedMaxHealth) - VANILLA_PLAYER_MAX_HEALTH;
    }
}
