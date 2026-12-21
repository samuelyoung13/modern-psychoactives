package com.example.psychoactives;

import org.apache.commons.lang3.tuple.Pair;
import net.minecraftforge.common.ForgeConfigSpec;

public final class ModConfigs {
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;

    static {
        Pair<Client, ForgeConfigSpec> client = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
        Pair<Common, ForgeConfigSpec> common = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = common.getLeft();
        COMMON_SPEC = common.getRight();
    }

    private ModConfigs() {}

    public static final class Client {
        public final ForgeConfigSpec.DoubleValue overlayIntensityMultiplier;
        public final ForgeConfigSpec.BooleanValue enableCameraRocking;
        public final ForgeConfigSpec.DoubleValue cameraRockingMultiplier;

        private Client(ForgeConfigSpec.Builder builder) {
            overlayIntensityMultiplier = builder.defineInRange("overlayIntensityMultiplier", 1.0D, 0.0D, 2.0D);
            enableCameraRocking = builder.define("enableCameraRocking", true);
            cameraRockingMultiplier = builder.defineInRange("cameraRockingMultiplier", 1.0D, 0.0D, 2.0D);
        }
    }

    public static final class Common {
        public final ForgeConfigSpec.IntValue highDurationSeconds;
        public final ForgeConfigSpec.DoubleValue cigaretteReleaseDamage;
        public final ForgeConfigSpec.BooleanValue narcanClearsVanillaEffects;

        private Common(ForgeConfigSpec.Builder builder) {
            highDurationSeconds = builder.defineInRange("highDurationSeconds", 90, 5, 600);
            cigaretteReleaseDamage = builder.defineInRange("cigaretteReleaseDamage", 1.0D, 0.0D, 20.0D);
            narcanClearsVanillaEffects = builder.define("narcanClearsVanillaEffects", false);
        }
    }
}