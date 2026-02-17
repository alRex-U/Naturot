package com.alrex.naturot.util;


import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class VecUtils {
    public static Vector3f toVector3f(Vec3i vec){
        return new Vector3f(vec.getX(),vec.getY(), vec.getZ());
    }

    public static Vec3 toVector3d(Vec3i vec){
        return new Vec3(vec.getX(),vec.getY(), vec.getZ());
    }

    public static Vector3f rotate(Vector3f vec, Quaternion rotation){
        Quaternion result=new Quaternion(rotation);
        Quaternion conj=new Quaternion(rotation);
        {
            conj.conj();
        }
        result.mul(new Quaternion(vec.x(), vec.y(), vec.z(),0));
        result.mul(conj);
        return new Vector3f(result.i(),result.j(),result.k());
    }
    public static Vec3 rotate(Vec3 vec, Quaternion rotation){
        Quaternion result=new Quaternion(rotation);
        Quaternion conj=new Quaternion(rotation);
        {
            conj.conj();
        }
        result.mul(new Quaternion((float) vec.x(), (float) vec.y(), (float) vec.z(),0));
        result.mul(conj);
        return new Vec3(result.i(),result.j(),result.k());
    }

    public static Vector3f getRandomUnit(RandomSource random){
        Vec3 vec=new Vec3(random.nextFloat()-0.5f,random.nextFloat()-0.5f,random.nextFloat()-0.5f).normalize();
        return vec != Vec3.ZERO ? new Vector3f(vec) : Vector3f.XP.copy();
    }
}
