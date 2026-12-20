package dev.nekotune.persistent_destruction.common;

import net.neoforged.neoforge.common.ModConfigSpec;

public class PDConfigSpec {

        /** Registered as {@code ModConfig.Type.COMMON} */
        public static final ModConfigSpec SPEC;

        static {
                final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
                SPEC = builder.build();
        }
}
