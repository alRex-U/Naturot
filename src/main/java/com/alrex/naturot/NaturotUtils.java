package com.alrex.naturot;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.vector.Vector3d;
import com.alrex.naturot.common.network.NaturotNetworkManager;
import com.alrex.naturot.common.network.packet.MsgChangeRotation;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;

public class NaturotUtils {
    public static void setRotation(Entity entity, Vector3d rotationAxis, float angularVelocity){
        if (entity instanceof IEulerRotatable){
            EulerRotation rotation= ((IEulerRotatable) entity).getRotation();
            if (rotation != null){
                rotation.setRotation(rotationAxis,angularVelocity);
            }
            if (!entity.level.isClientSide()){
                NaturotNetworkManager.postChangeRotation(new MsgChangeRotation.Entry(entity,rotationAxis,angularVelocity));
            }
        }
    }
}
