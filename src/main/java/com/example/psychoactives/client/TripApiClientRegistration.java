package com.example.psychoactives.client;

import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.registries.RegistryObject;
import com.example.psychoactives.ModConfigs;
import com.example.psychoactives.ModEffects;
import com.example.psychoactives.ModItems;
import org.example.lsdtrip.TripAPI;

public final class TripApiClientRegistration {
    private static final DoubleSupplier OVERLAY_INTENSITY =
            () -> ModConfigs.CLIENT.overlayIntensityMultiplier.get();

    private static int cocaineTotalDurationTicks = -1;
    private static int cocaineLastRemainingTicks = -1;

    private TripApiClientRegistration() {}

    public static void register() {
        TripAPI.setOverlayDurationSeconds(() -> ModConfigs.COMMON.highDurationSeconds.get());
        registerEffectOverlay("high", ModEffects.HIGH);
        registerEffectOverlay("lsd_trip", ModEffects.LSD_TRIP);
        registerEffectOverlay("mushroom_trip", ModEffects.MUSHROOM_TRIP);
        registerEffectOverlay("meth_rush", ModEffects.METH_RUSH);
        registerEffectOverlay("ketamine_dissociation", ModEffects.KETAMINE_DISSOCIATION);
        registerEffectOverlay("nitrous_rush", ModEffects.NITROUS_RUSH);
        TripAPI.registerOverlay("mdma", itemSignal(ModItems.MDMA), OVERLAY_INTENSITY);
        TripAPI.registerOverlay("narcan", itemSignal(ModItems.NARCAN), OVERLAY_INTENSITY);
        TripAPI.registerOverlay("cigarette", new TripAPI.OverlayCallback() {
            @Override
            public MobEffectInstance getEffect(Player player) {
                return null;
            }

            @Override
            public boolean matchesItem(ItemStack stack) {
                return stack.is(ModItems.NICTOTINE.get());
            }

            @Override
            public boolean isActive(Player player) {
                return player.isUsingItem() && matchesItem(player.getUseItem());
            }
        }, OVERLAY_INTENSITY);
        for (ModItems.Category category : ModItems.Category.values()) {
            TripAPI.registerTabFilter(category.label(), () -> ModItems.displayItems(category));
        }
        TripAPI.registerCameraModifier("cocaine", TripApiClientRegistration::modifyCocaineCamera,
                () -> ModConfigs.CLIENT.enableCameraRocking.get(),
                () -> ModConfigs.CLIENT.cameraRockingMultiplier.get());
    }

    private static void registerEffectOverlay(String key, RegistryObject<MobEffect> effect) {
        TripAPI.registerOverlay(key, player -> player.getEffect(effect.getHolder().orElseThrow()), OVERLAY_INTENSITY);
    }

    private static TripAPI.OverlayCallback itemSignal(RegistryObject<Item> item) {
        return new TripAPI.OverlayCallback() {
            @Override
            public MobEffectInstance getEffect(Player player) {
                return null;
            }

            @Override
            public boolean matchesItem(ItemStack stack) {
                return stack.is(item.get());
            }
        };
    }

    private static void modifyCocaineCamera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            resetCocaineRamp();
            return;
        }
        if (event.getCamera().entity() != player) {
            return;
        }

        float strength = cocaineIntensity(player);
        if (strength <= 0.0F) {
            return;
        }

        double time = System.nanoTime() / 1_000_000_000.0;
        float slowRock = (float) Math.sin(time * 0.43 + Math.sin(time * 0.13) * 0.7);
        float sideTilt = (float) Math.sin(time * 0.29 + Math.cos(time * 0.17) * 0.5);
        event.setRoll(event.getRoll() + slowRock * (0.25F + strength * 13.0F));
        event.setYaw(event.getYaw() + sideTilt * (0.1F + strength * 3.8F));
        event.setPitch(event.getPitch() + (float) Math.cos(time * 0.37) * (0.1F + strength * 2.4F));
    }

    private static float cocaineIntensity(Player player) {
        MobEffectInstance instance = player.getEffect(ModEffects.COCAINE_RUSH.getHolder().orElseThrow());
        if (instance == null) {
            resetCocaineRamp();
            return 0.0F;
        }

        int remaining = instance.getDuration();
        if (cocaineTotalDurationTicks < 0 || remaining > cocaineLastRemainingTicks + 20) {
            cocaineTotalDurationTicks = remaining;
        }
        cocaineLastRemainingTicks = remaining;

        int elapsed = Math.max(0, cocaineTotalDurationTicks - remaining);
        int rampTicks = Math.max(1, cocaineTotalDurationTicks * 2 / 3);
        int fadeTicks = Math.max(1, cocaineTotalDurationTicks / 9);
        float progress = Math.min(1.0F, elapsed / (float) rampTicks);
        float rising = smoothStep(progress);
        float fade = Math.min(1.0F, Math.max(0.0F, remaining / (float) fadeTicks));
        return rising * fade;
    }

    private static void resetCocaineRamp() {
        cocaineTotalDurationTicks = -1;
        cocaineLastRemainingTicks = -1;
    }

    private static float smoothStep(float value) {
        float x = Math.max(0.0F, Math.min(1.0F, value));
        return x * x * (3.0F - 2.0F * x);
    }
}