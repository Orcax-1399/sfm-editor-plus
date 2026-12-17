package dev.orcas.sfmplus;

import net.neoforged.neoforge.common.ModConfigSpec;

final class Settings {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.BooleanValue AUTO = BUILDER
            .translation("sfmplus.configuration.autoComplete")
            .comment("Suggest matching prefixes even if SFM hints are OFF.")
            .define("autoComplete",true);
    static final ModConfigSpec SPEC = BUILDER.build();
}
