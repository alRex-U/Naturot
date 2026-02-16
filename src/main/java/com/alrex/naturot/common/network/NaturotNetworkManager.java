package com.alrex.naturot.common.network;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import com.alrex.naturot.Naturot;
import com.alrex.naturot.common.network.packet.MsgChangeRotation;

import java.util.SortedMap;
import java.util.TreeMap;

public class NaturotNetworkManager {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Naturot.MOD_ID, "network"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals
    );

    private static SortedMap<Integer,MsgChangeRotation.Entry> changeRotationEntries=new TreeMap<>();

    public static void postChangeRotation(MsgChangeRotation.Entry entry){
        changeRotationEntries.put(entry.getEntityID(), entry);
    }

    public static void sendPendingEntries(){
        if (!changeRotationEntries.isEmpty()){
            INSTANCE.send(PacketDistributor.ALL.noArg(), new MsgChangeRotation(changeRotationEntries.values()));
            changeRotationEntries=new TreeMap<>();
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerPacketsInClient(){
        int id=0;
        INSTANCE.registerMessage(id++, MsgChangeRotation.class,MsgChangeRotation::write,MsgChangeRotation::read,MsgChangeRotation::handle);
    }
    @OnlyIn(Dist.DEDICATED_SERVER)
    public static void registerPacketsInDedicatedServer(){
        int id=0;
        INSTANCE.registerMessage(id++, MsgChangeRotation.class,MsgChangeRotation::write,MsgChangeRotation::read,null);
    }
}
