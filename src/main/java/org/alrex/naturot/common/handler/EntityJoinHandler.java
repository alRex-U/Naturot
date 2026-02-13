package org.alrex.naturot.common.handler;

import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.alrex.naturot.common.network.NaturotNetworkManager;
import org.alrex.naturot.common.network.packet.MsgChangeRotation;
import org.alrex.naturot.common.rotation.EulerRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;
import org.alrex.naturot.util.VecUtils;

import java.util.Random;

public class EntityJoinHandler {
    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event){
        Entity entity=event.getEntity();
        if (entity instanceof IEulerRotatable){
            EulerRotation rotation= ((IEulerRotatable) entity).getRotation();
            if (!rotation.isRotating()) {
                Random rand = event.getWorld().getRandom();
                rotation.setRotationAxis(VecUtils.getRandomUnit(rand));
                rotation.setAngularVelocity((float) (rand.nextDouble() * Math.PI / 40.));
            }
            NaturotNetworkManager.postChangeRotation(new MsgChangeRotation.Entry(entity));
        }
    }
}
