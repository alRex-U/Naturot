package org.alrex.naturot;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.alrex.naturot.common.handler.EntityJoinHandler;
import org.alrex.naturot.common.handler.TickHandler;
import org.alrex.naturot.common.network.NaturotNetworkManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Naturot.MOD_ID)
public class Naturot {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID="naturot";

    public Naturot() {
        NaturotNetworkManager.registerPackets();

        MinecraftForge.EVENT_BUS.register(TickHandler.class);
        MinecraftForge.EVENT_BUS.register(EntityJoinHandler.class);
    }
}
