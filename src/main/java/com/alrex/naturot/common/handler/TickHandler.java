package com.alrex.naturot.common.handler;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.alrex.naturot.common.network.NaturotNetworkManager;

public class TickHandler {
    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event){
       if (event.phase == TickEvent.Phase.START)return;
       NaturotNetworkManager.sendPendingEntries();
    }
}
