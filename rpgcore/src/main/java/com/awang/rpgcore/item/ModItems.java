package com.awang.rpgcore.item;

import com.awang.rpgcore.RPGCore;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RPGCore.MOD_ID);

    public static final DeferredItem<Item> APPRENTICE_SWORD =
            ITEMS.registerItem("apprentice_sword", props -> new Item(props.stacksTo(1)));

    public static final DeferredItem<Item> APPRENTICE_STAFF =
            ITEMS.registerItem("apprentice_staff", props -> new MageStaffItem(props.stacksTo(1)));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(APPRENTICE_SWORD.get());
            event.accept(APPRENTICE_STAFF.get());
        }
    }
}
