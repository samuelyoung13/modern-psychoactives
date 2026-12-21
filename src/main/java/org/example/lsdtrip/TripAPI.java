package org.example.lsdtrip;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.example.lsdtrip.client.CreativeTabScreen;
import org.example.lsdtrip.client.TripOverlay;

@Mod("tripapi")
public final class TripAPI {
    public static final String MOD_ID = "tripapi";
    public static final Map<String, OverlayCallback> OVERLAYS = new LinkedHashMap<>();
    public static final Map<String, DoubleSupplier> OVERLAY_INTENSITY_MULTIPLIERS = new LinkedHashMap<>();
    public static final Map<String, CameraModifierCallback> CAMERA_MODIFIERS = new LinkedHashMap<>();
    public static final Map<String, BooleanSupplier> CAMERA_MODIFIER_ENABLED = new LinkedHashMap<>();
    public static final Map<String, DoubleSupplier> CAMERA_MODIFIER_MULTIPLIERS = new LinkedHashMap<>();
    public static final Map<String, Supplier<List<ItemStack>>> TAB_FILTERS = new LinkedHashMap<>();
    private static IntSupplier overlayDurationSeconds = () -> 90;

    public TripAPI(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TripOverlay.register();
            CreativeTabScreen.register();
        }
    }

    public static void registerOverlay(String id, OverlayCallback callback) {
        registerOverlay(id, callback, () -> 1.0D);
    }

    public static void registerOverlay(String id, OverlayCallback callback, DoubleSupplier intensityMultiplier) {
        String key = Objects.requireNonNull(id);
        OVERLAYS.put(key, Objects.requireNonNull(callback));
        OVERLAY_INTENSITY_MULTIPLIERS.put(key, Objects.requireNonNull(intensityMultiplier));
    }

    public static double getOverlayIntensityMultiplier(String id) {
        DoubleSupplier multiplier = OVERLAY_INTENSITY_MULTIPLIERS.get(id);
        return multiplier == null ? 1.0D : clampMultiplier(multiplier.getAsDouble());
    }

    public static void setOverlayDurationSeconds(IntSupplier durationSeconds) {
        overlayDurationSeconds = Objects.requireNonNull(durationSeconds);
    }

    public static int getOverlayDurationSeconds() {
        return Math.max(1, overlayDurationSeconds.getAsInt());
    }

    public static void registerCameraModifier(String id, CameraModifierCallback callback) {
        registerCameraModifier(id, callback, () -> true, () -> 1.0D);
    }

    public static void registerCameraModifier(String id, CameraModifierCallback callback,
                                              BooleanSupplier enabled, DoubleSupplier intensityMultiplier) {
        String key = Objects.requireNonNull(id);
        CAMERA_MODIFIERS.put(key, Objects.requireNonNull(callback));
        CAMERA_MODIFIER_ENABLED.put(key, Objects.requireNonNull(enabled));
        CAMERA_MODIFIER_MULTIPLIERS.put(key, Objects.requireNonNull(intensityMultiplier));
    }

    public static boolean isCameraModifierEnabled(String id) {
        BooleanSupplier enabled = CAMERA_MODIFIER_ENABLED.get(id);
        return enabled == null || enabled.getAsBoolean();
    }

    public static double getCameraModifierMultiplier(String id) {
        DoubleSupplier multiplier = CAMERA_MODIFIER_MULTIPLIERS.get(id);
        return multiplier == null ? 1.0D : clampMultiplier(multiplier.getAsDouble());
    }

    public static void registerTabFilter(String id, Supplier<List<ItemStack>> callback) {
        TAB_FILTERS.put(Objects.requireNonNull(id), Objects.requireNonNull(callback));
    }

    private static double clampMultiplier(double multiplier) {
        return Double.isFinite(multiplier) ? Math.max(0.0D, Math.min(2.0D, multiplier)) : 1.0D;
    }

    @FunctionalInterface
    public interface OverlayCallback {
        MobEffectInstance getEffect(Player player);

        default boolean matchesItem(ItemStack itemStack) {
            return false;
        }

        default boolean isActive(Player player) {
            return getEffect(player) != null;
        }
    }

    @FunctionalInterface
    public interface CameraModifierCallback {
        void modify(ViewportEvent.ComputeCameraAngles event);
    }
}