package com.zeml.rotp_zmca;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RipplesAliveAddon.MOD_ID)
public class RipplesAliveAddon {
    // The value here should match an entry in the META-INF/mods.toml file
    public static final String MOD_ID = "rotp_zmca";
    public static final Logger LOGGER = LogManager.getLogger();

    public RipplesAliveAddon() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();


    }

    public static Logger getLogger() {
        return LOGGER;
    }
}
