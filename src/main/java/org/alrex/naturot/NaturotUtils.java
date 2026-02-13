package org.alrex.naturot;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.alrex.naturot.common.network.NaturotNetworkManager;
import org.alrex.naturot.common.network.packet.MsgChangeRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;

public class NaturotUtils {
    public static void setRotation(Entity entity, Vec3 rotationAxis, float angularVelocity){
        if (entity instanceof IEulerRotatable rotatable){
            var rotation= rotatable.getRotation();
            if (rotation != null){
                rotation.setRotation(rotationAxis,angularVelocity);
            }
            if (!entity.level.isClientSide()){
                NaturotNetworkManager.postChangeRotation(new MsgChangeRotation.Entry(entity,rotationAxis,angularVelocity));
            }
        }
    }
}
