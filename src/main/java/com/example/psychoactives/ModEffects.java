package com.example.psychoactives;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, LsdTripMod.MOD_ID);

    public static final RegistryObject<MobEffect> HIGH = EFFECTS.register("high",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0xC64DFF) {});
    public static final RegistryObject<MobEffect> LSD_TRIP = register("lsd_trip", 0xAA45FF);
    public static final RegistryObject<MobEffect> MUSHROOM_TRIP = register("mushroom_trip", 0xF454E8);
    public static final RegistryObject<MobEffect> METH_RUSH = register("meth_rush", 0x42A6FF);
    public static final RegistryObject<MobEffect> COCAINE_RUSH = register("cocaine_rush", 0xEDE7D8);
    public static final RegistryObject<MobEffect> KETAMINE_DISSOCIATION = register("ketamine_dissociation", 0xB6D9FF);
    public static final RegistryObject<MobEffect> NITROUS_RUSH = register("nitrous_rush", 0xE6F7FF);
    private ModEffects() {}

    private static RegistryObject<MobEffect> register(String name, int color) {
        return EFFECTS.register(name, () -> new MobEffect(MobEffectCategory.HARMFUL, color) {});
    }
}
