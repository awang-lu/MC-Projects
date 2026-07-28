package com.awang.rpgcore.weapon;

import com.awang.rpgcore.item.ModItems;
import com.awang.rpgcore.profession.RpgClass;
import net.minecraft.world.item.ItemStack;

public final class RpgWeaponService {
    private RpgWeaponService() {
    }

    public static RpgWeaponType weaponTypeFor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return RpgWeaponType.NONE;
        }

        if (stack.is(ModItems.APPRENTICE_SWORD.get())) {
            return RpgWeaponType.SWORD;
        }

        if (stack.is(ModItems.APPRENTICE_STAFF.get())) {
            return RpgWeaponType.STAFF;
        }

        return RpgWeaponType.NONE;
    }

    public static ItemStack starterWeaponFor(RpgClass rpgClass) {
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> new ItemStack(ModItems.APPRENTICE_SWORD.get());
            case MAGE -> new ItemStack(ModItems.APPRENTICE_STAFF.get());
            case NONE -> ItemStack.EMPTY;
        };
    }

    public static String starterWeaponNameFor(RpgClass rpgClass) {
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> "Apprentice Sword";
            case MAGE -> "Apprentice Staff";
            case NONE -> "None";
        };
    }
}
