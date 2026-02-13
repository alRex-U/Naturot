package org.alrex.naturot.util;

public class MathUtils {
    public static double normalizeRadian(double angleRad){
        return angleRad-Math.PI* Math.floor(angleRad/Math.PI+0.5f);
    }
    public static double rotLerp(double factor, double startRad, double endRad) {
        return startRad + factor * normalizeRadian(endRad-startRad);
    }
}
