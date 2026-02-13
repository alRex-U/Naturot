package org.alrex.naturot.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.alrex.naturot.NaturotUtils;
import org.alrex.naturot.common.rotation.IEulerRotatable;

import java.util.Random;

public class EntityUtils {
    public static void applyBasicRotation(Entity entity, Vec3 movement){
        if (!(entity instanceof IEulerRotatable))return;
        Random random=entity.level.getRandom();
        float rotVelocity= (float)(random.nextDouble()*movement.length()*Math.PI);
        Vec3 axis=movement.multiply(1.0+random.nextDouble()*0.1,random.nextDouble()*0.1,1.0+random.nextDouble()*0.1).yRot((float) (Math.PI/2f)).normalize();
        if (axis == Vec3.ZERO){
            return;
        }
        NaturotUtils.setRotation(entity,axis,rotVelocity);
    }
}
