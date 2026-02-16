package com.alrex.naturot.client.render;

import net.minecraft.util.Direction;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Vector3i;
import net.minecraft.world.IBlockDisplayReader;
import com.alrex.naturot.util.VecUtils;

public class CachedShade {
    private static final Vector3f[] NORMAL_VEC;
    static {
        NORMAL_VEC = new Vector3f[Direction.values().length];

        for (int i=0;i< Direction.values().length;i++){
            Vector3i normal=Direction.values()[i].getNormal();
            NORMAL_VEC[i]= VecUtils.toVector3f(normal);
        }
    }

    private final float unshade;
    private final float[] shades=new float[Direction.values().length];
    public CachedShade(IBlockDisplayReader blockDisplayReader){
        for (int i=0;i< shades.length;i++){
            shades[i]=blockDisplayReader.getShade(Direction.values()[i],true);
        }
        unshade=blockDisplayReader.getShade(Direction.UP,false);
    }

    public float getShade(Vector3f normal,boolean shade){
        if (shade) {
            float dotSum=0;
            float shadeSum=0;
            for (int i = 0; i < shades.length; i++) {
                float dot=normal.dot(NORMAL_VEC[i]);
                if (dot<0) continue;
                dotSum+=dot;
                shadeSum+=shades[i]*dot;
            }
            return shadeSum/dotSum;
        }else {
            return unshade;
        }
    }

    public float getDefault(){
        return 1.0f;
    }
}
