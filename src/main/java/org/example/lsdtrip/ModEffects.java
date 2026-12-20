package org.example.lsdtrip;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class ModEffects {
    public static final Holder<MobEffect> HIGH = register("high", 0xC64DFF);
    public static final Holder<MobEffect> LSD_TRIP = register("lsd_trip", 0xAA45FF);
    public static final Holder<MobEffect> MUSHROOM_TRIP = register("mushroom_trip", 0xF454E8);
    public static final Holder<MobEffect> METH_RUSH = register("meth_rush", 0x42A6FF);
    public static final Holder<MobEffect> COCAINE_RUSH = register("cocaine_rush", 0xEDE7D8);
    public static final Holder<MobEffect> KETAMINE_DISSOCIATION = register("ketamine_dissociation", 0xB6D9FF);
    public static final Holder<MobEffect> NITROUS_RUSH = register("nitrous_rush", 0xE6F7FF);

    private ModEffects() {}

    public static void initialize() {}

    private static Holder<MobEffect> register(String name, int color) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                Identifier.fromNamespaceAndPath(LsdTripMod.MOD_ID, name),
                new MobEffect(MobEffectCategory.HARMFUL, color) {});
    }
}
