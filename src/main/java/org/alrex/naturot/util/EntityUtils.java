package org.alrex.naturot.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.vector.Vector3d;
import org.alrex.naturot.NaturotUtils;
import org.alrex.naturot.common.rotation.IEulerRotatable;

import java.util.Random;

public class EntityUtils {
    public static void applyBasicRotation(Entity entity, Vector3d movement){
        if (!(entity instanceof IEulerRotatable))return;
        Random random=entity.level.getRandom();
        float rotVelocity= (float)(random.nextDouble()*movement.length()*Math.PI);
        Vector3d axis=movement.multiply(1.0+random.nextDouble()*0.1,random.nextDouble()*0.1,1.0+random.nextDouble()*0.1).yRot((float) (Math.PI/2f)).normalize();
        if (axis == Vector3d.ZERO){
            return;
        }
        NaturotUtils.setRotation(entity,axis,rotVelocity);
    }
}
