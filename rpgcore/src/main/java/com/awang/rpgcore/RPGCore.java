package com.awang.rpgcore;

import com.awang.rpgcore.attributes.RpgPlayerAttributeApplier;
import com.awang.rpgcore.command.RpgCommands;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.event.CombatEvents;
import com.awang.rpgcore.event.KillRewardEvents;
import com.awang.rpgcore.event.ManaEvents;
import com.awang.rpgcore.item.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(RPGCore.MOD_ID)
public class RPGCore {
    public static final String MOD_ID = "rpgcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("正在加载 RPGCore");
        ModAttachments.register(modEventBus);
        ModItems.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(RpgCommands::register);
        NeoForge.EVENT_BUS.addListener(KillRewardEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(RpgPlayerAttributeApplier::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(RpgPlayerAttributeApplier::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(CombatEvents::onLivingDamagePre);
        NeoForge.EVENT_BUS.addListener(ManaEvents::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(ManaEvents::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(ManaEvents::onPlayerTick);
    }
}
