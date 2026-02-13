package org.alrex.naturot;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.alrex.naturot.common.handler.TickHandler;
import org.alrex.naturot.common.network.NaturotNetworkManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Naturot.MOD_ID)
public class Naturot {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID="naturot";

    public Naturot() {
        MinecraftForge.EVENT_BUS.register(TickHandler.class);

        FMLJavaModLoadingContext.get().getModEventBus().register(this);

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER,NaturotConfig.Server.BUILT_CONFIG);
    }

    @SubscribeEvent
    public void setupInClient(FMLClientSetupEvent event){
        NaturotNetworkManager.registerPacketsInClient();
    }
    @SubscribeEvent
    public void setupInDedicatedServer(FMLDedicatedServerSetupEvent event){
        NaturotNetworkManager.registerPacketsInDedicatedServer();
    }
}
