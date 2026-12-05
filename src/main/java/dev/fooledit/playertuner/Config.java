package dev.fooledit.playertuner;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ALLOW_NON_OP_ON_DEDICATED_SERVER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("security");
        ALLOW_NON_OP_ON_DEDICATED_SERVER = builder
                .comment("Allow players without permission level 2 to use the editor on a dedicated server.")
                .define("allowNonOpOnDedicatedServer", false);
        builder.pop();
        SPEC = builder.build();
    }

    private Config() {
    }
}
