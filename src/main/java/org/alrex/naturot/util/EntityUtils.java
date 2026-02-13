package org.alrex.naturot.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import org.alrex.naturot.common.network.NaturotNetworkManager;
import org.alrex.naturot.common.network.packet.MsgChangeRotation;
import org.alrex.naturot.common.rotation.EulerRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;

import java.util.Random;

public class EntityUtils {
    public static void applyBasicRotation(Entity entity, Vector3d movement){
        if (!(entity instanceof IEulerRotatable))return;
        EulerRotation rotation = ((IEulerRotatable)entity).getRotation();

        Random random=entity.level.getRandom();
        double rotVelocity= random.nextDouble()*movement.length()*Math.PI;
        Vector3d axis=movement.multiply(1.0+random.nextDouble()*0.1,random.nextDouble()*0.1,1.0+random.nextDouble()*0.1).yRot((float) (Math.PI/2f)).normalize();
        if (axis != Vector3d.ZERO){
            rotation.setRotationAxis(new Vector3f(axis));
            rotation.setAngularVelocity((float) rotVelocity);
        }
        NaturotNetworkManager.postChangeRotation(new MsgChangeRotation.Entry(entity));
    }
}
