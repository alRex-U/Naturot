package org.alrex.naturot;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.util.math.vector.Vector3f;
import org.alrex.naturot.common.network.NaturotNetworkManager;
import org.alrex.naturot.common.network.packet.MsgChangeRotation;
import org.alrex.naturot.common.rotation.EulerRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;

public class NaturotUtils {
    public static void setInitialRotation(Entity entity, Vector3f rotationAxis, float angularVelocity){
        if (entity instanceof IEulerRotatable){
            EulerRotation rotation= ((IEulerRotatable) entity).getRotation();
            rotation.setRotationAxis(rotationAxis);
            rotation.setAngularVelocity(angularVelocity);
        }
    }
    public static void setRotation(Entity entity, Vector3f rotationAxis, float angularVelocity){
        if (entity instanceof IEulerRotatable){
            EulerRotation rotation= ((IEulerRotatable) entity).getRotation();
            rotation.setRotationAxis(rotationAxis);
            rotation.setAngularVelocity(angularVelocity);
            NaturotNetworkManager.postChangeRotation(new MsgChangeRotation.Entry(entity));
        }
    }

    public static void addRotation(Entity entity, Vector3f rotationAxis, float angularVelocity){
        if (entity instanceof IEulerRotatable){
            EulerRotation rotation= ((IEulerRotatable) entity).getRotation();
            Vector3f currentRotation=rotation.getRotationAxis();
            float currentAngularVelocity=rotation.getAngularVelocity();
            currentRotation.mul(currentAngularVelocity);
            rotationAxis.mul(angularVelocity);
            currentRotation.add(rotationAxis);

            if (!currentRotation.normalize()){
                rotation.setRotationAxis(Vector3f.XP);
                angularVelocity=0;
            }
            rotation.setAngularVelocity(angularVelocity);
            NaturotNetworkManager.postChangeRotation(new MsgChangeRotation.Entry(entity));
        }
    }
}
