package org.alrex.naturot;

import net.minecraftforge.common.ForgeConfigSpec;

public class NaturotConfig {
    public static class Server{
        private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
        public static final ForgeConfigSpec BUILT_CONFIG;

        public static final ForgeConfigSpec.DoubleValue DEFAULT_ROTATION_VELOCITY;

        static {
            DEFAULT_ROTATION_VELOCITY = BUILDER
                    .comment(
                            "Maximum angular velocity for default rotation, in radian unit",
                            "Set this to 0 to stop default rotation"
                    )
                    .defineInRange(
                            "default_rotation_velocity",
                            Math.PI/40,0,2.*Math.PI
                    );
            BUILT_CONFIG=BUILDER.build();
        }
    }
}
