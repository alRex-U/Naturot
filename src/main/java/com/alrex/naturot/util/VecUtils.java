package com.alrex.naturot.util;


import net.minecraft.client.renderer.entity.SnowGolemRenderer;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

import java.util.Random;

public class VecUtils {
    public static Vector3f toVector3f(Vec3i vec){
        return new Vector3f(vec.getX(),vec.getY(), vec.getZ());
    }

    public static Vec3 toVector3d(Vec3i vec){
        return new Vec3(vec.getX(),vec.getY(), vec.getZ());
    }


    public static Vector3f rotate(Vector3f vec, AxisAngle4f rotation){
        return rotate(vec,new Quaternionf(rotation));
    }
    public static Vector3f rotate(Vector3f vec, Quaternionfc rotation){
        var result=new Quaternionf(rotation);
        var conj=new Quaternionf(rotation);
        {
            conj.conjugate();
        }
        result.mul(new Quaternionf(vec.x(), vec.y(), vec.z(),0));
        result.mul(conj);
        return new Vector3f(result.x(),result.y(),result.z());
    }
    public static Vec3 rotate(Vec3 vec, Quaternionfc rotation){
        var result=new Quaternionf(rotation);
        var conj=new Quaternionf(rotation);
        {
            conj.conjugate();
        }
        result.mul(new Quaternionf((float) vec.x(), (float) vec.y(), (float) vec.z(),0));
        result.mul(conj);
        return new Vec3(result.x(),result.y(),result.z());
    }

    public static Vector3f getRandomUnit(RandomSource random){
        var vec=new Vector3f(random.nextFloat()-0.5f,random.nextFloat()-0.5f,random.nextFloat()-0.5f);
        if (normalize(vec)){
            return vec;
        }
        return new Vector3f(1,0,0);
    }

    public static boolean normalize(Vector3f vector){
        if (vector.lengthSquared() > 1e-4){
            vector.normalize();
            return true;
        }
        return false;
    }
}
