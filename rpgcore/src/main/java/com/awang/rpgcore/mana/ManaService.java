package com.awang.rpgcore.mana;

import com.awang.rpgcore.attributes.AttributeService;
import com.awang.rpgcore.attributes.RpgAttributes;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.profession.RpgClass;

public final class ManaService {
    private ManaService() {
    }

    public static int maxMana(RpgClass rpgClass, int level) {
        RpgClass safeClass = rpgClass == null ? RpgClass.NONE : rpgClass;
        if (safeClass != RpgClass.MAGE) {
            return 0;
        }
        RpgAttributes attributes = AttributeService.calculate(safeClass, level);
        return 20 + attributes.intelligence() * 5;
    }

    public static void initializeIfNeeded(PlayerRpgData data, RpgClass rpgClass, int level) {
        if (!data.manaInitialized()) {
            refill(data, rpgClass, level);
            data.setManaInitialized(true);
        }
    }

    public static void clamp(PlayerRpgData data, RpgClass rpgClass, int level) {
        int max = maxMana(rpgClass, level);
        if (data.currentMana() > max) {
            data.setCurrentMana(max);
        }
    }

    public static void refill(PlayerRpgData data, RpgClass rpgClass, int level) {
        data.setCurrentMana(maxMana(rpgClass, level));
        // Any full refill (login init, respawn, class selection, level-up) also marks
        // the data as initialized so mana invariants stay consistent.
        data.setManaInitialized(true);
    }

    public static boolean spend(PlayerRpgData data, int amount) {
        if (amount <= 0) {
            return false;
        }
        if (data.currentMana() < amount) {
            return false;
        }
        data.setCurrentMana(data.currentMana() - amount);
        return true;
    }

    public static void regenerate(PlayerRpgData data, RpgClass rpgClass, int level, int amount) {
        int max = maxMana(rpgClass, level);
        if (max <= 0) {
            return;
        }
        int newMana = Math.min(data.currentMana() + amount, max);
        data.setCurrentMana(newMana);
    }
}
