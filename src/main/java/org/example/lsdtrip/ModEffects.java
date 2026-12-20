package org.example.lsdtrip;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, LsdTripMod.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> HIGH = EFFECTS.register("high",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0xC64DFF) {});
    public static final DeferredHolder<MobEffect, MobEffect> LSD_TRIP = register("lsd_trip", 0xAA45FF);
    public static final DeferredHolder<MobEffect, MobEffect> MUSHROOM_TRIP = register("mushroom_trip", 0xF454E8);
    public static final DeferredHolder<MobEffect, MobEffect> METH_RUSH = register("meth_rush", 0x42A6FF);
    public static final DeferredHolder<MobEffect, MobEffect> COCAINE_RUSH = register("cocaine_rush", 0xEDE7D8);
    public static final DeferredHolder<MobEffect, MobEffect> KETAMINE_DISSOCIATION = register("ketamine_dissociation", 0xB6D9FF);
    public static final DeferredHolder<MobEffect, MobEffect> NITROUS_RUSH = register("nitrous_rush", 0xE6F7FF);
    private ModEffects() {}

    private static DeferredHolder<MobEffect, MobEffect> register(String name, int color) {
        return EFFECTS.register(name, () -> new MobEffect(MobEffectCategory.HARMFUL, color) {});
    }
}
