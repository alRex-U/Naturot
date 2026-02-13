package org.alrex.naturot.util;

import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Vector3i;

import java.util.Random;

public class VecUtils {
    public static Vector3f toVector3f(Vector3i vec){
        return new Vector3f(vec.getX(),vec.getY(), vec.getZ());
    }

    public static Vector3d toVector3d(Vector3i vec){
        return new Vector3d(vec.getX(),vec.getY(), vec.getZ());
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
    public static Vector3d rotate(Vector3d vec, Quaternion rotation){
        Quaternion result=new Quaternion(rotation);
        Quaternion conj=new Quaternion(rotation);
        {
            conj.conj();
        }
        result.mul(new Quaternion((float) vec.x(), (float) vec.y(), (float) vec.z(),0));
        result.mul(conj);
        return new Vector3d(result.i(),result.j(),result.k());
    }

    public static Vector3f getRandomUnit(Random random){
        Vector3d vec=new Vector3d(random.nextFloat()-0.5f,random.nextFloat()-0.5f,random.nextFloat()-0.5f).normalize();
        return vec != Vector3d.ZERO ? new Vector3f(vec) : Vector3f.XP.copy();
    }
}
