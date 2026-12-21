package org.example.lsdtrip.client;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.example.lsdtrip.TripAPI;

/** Timed, client-only visuals for drug-specific effect markers. */
public final class TripOverlay {
    private static final long MDMA_SIGNAL_TIMEOUT_NANOS = 5_000_000_000L;
    private static final Random RANDOM = new Random();
    private static final Map<TripKind, RampState> RAMPS = new EnumMap<>(TripKind.class);

    private static long mdmaSignalAt;
    private static long mdmaStartedAt;
    private static boolean narcanSuppressed;

    private TripOverlay() {}

    public static void register() {
        AddGuiOverlayLayersEvent.BUS.addListener(TripOverlay::addLayer);
        ViewportEvent.ComputeCameraAngles.BUS.addListener(TripOverlay::computeCameraAngles);
        PlayerInteractEvent.RightClickItem.BUS.addListener(TripOverlay::onRightClickItem);
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!event.getLevel().isClientSide()) {
            return;
        }
        if (matchesItem("narcan", event.getItemStack())) {
            clearOverlayState();
        } else if (matchesItem("mdma", event.getItemStack())) {
            mdmaSignalAt = System.nanoTime();
            mdmaStartedAt = 0L;
        }
    }

    private static boolean matchesItem(String overlay, ItemStack itemStack) {
        TripAPI.OverlayCallback callback = TripAPI.OVERLAYS.get(overlay);
        return callback != null && callback.matchesItem(itemStack);
    }

    private static void clearOverlayState() {
        RAMPS.clear();
        mdmaSignalAt = 0L;
        mdmaStartedAt = 0L;
        narcanSuppressed = true;
    }

    private static void addLayer(AddGuiOverlayLayersEvent event) {
        Identifier layer = Identifier.fromNamespaceAndPath(TripAPI.MOD_ID, "trip_overlay");
        event.getLayeredDraw().add(ForgeLayeredDraw.HOTBAR_AND_DECOS, layer, TripOverlay::render);
        event.getLayeredDraw().putBelow(ForgeLayeredDraw.HOTBAR_AND_DECOS, layer,
                ForgeLayeredDraw.SPECTATOR_HOTBAR);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            clearTransientState();
            narcanSuppressed = false;
            return;
        }
        if (narcanSuppressed) {
            if (hasDrugOverlayEffects(minecraft)) {
                return;
            }
            narcanSuppressed = false;
        }

        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        double time = System.nanoTime() / 1_000_000_000.0;
        drawCategoryEffects(minecraft, graphics, width, height, time);
    }

    private static void clearTransientState() {
        RAMPS.clear();
        mdmaSignalAt = 0L;
        mdmaStartedAt = 0L;
    }

    private static void computeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null
                || event.getCamera().entity() != minecraft.player) {
            return;
        }

        float strength = markerIntensity(minecraft, TripKind.COCAINE,
                getOverlayEffect(minecraft, "cocaine_rush"));
        if (TripAPI.isCameraModifierEnabled("cocaine") && strength > 0.0F) {
            double time = System.nanoTime() / 1_000_000_000.0;
            float multiplier = (float) TripAPI.getCameraModifierMultiplier("cocaine");
            float slowRock = (float) Math.sin(time * 0.43 + Math.sin(time * 0.13) * 0.7);
            float sideTilt = (float) Math.sin(time * 0.29 + Math.cos(time * 0.17) * 0.5);
            event.setRoll(event.getRoll() + slowRock * (0.25F + strength * 13.0F) * multiplier);
            event.setYaw(event.getYaw() + sideTilt * (0.1F + strength * 3.8F) * multiplier);
            event.setPitch(event.getPitch()
                    + (float) Math.cos(time * 0.37) * (0.1F + strength * 2.4F) * multiplier);
        }

        for (Map.Entry<String, TripAPI.CameraModifierCallback> entry : TripAPI.CAMERA_MODIFIERS.entrySet()) {
            String id = entry.getKey();
            if (!TripAPI.isCameraModifierEnabled(id)) {
                continue;
            }
            float roll = event.getRoll();
            float yaw = event.getYaw();
            float pitch = event.getPitch();
            entry.getValue().modify(event);
            double multiplier = TripAPI.getCameraModifierMultiplier(id);
            event.setRoll(roll + (event.getRoll() - roll) * (float) multiplier);
            event.setYaw(yaw + (event.getYaw() - yaw) * (float) multiplier);
            event.setPitch(pitch + (event.getPitch() - pitch) * (float) multiplier);
        }
    }

    private static boolean hasDrugOverlayEffects(Minecraft minecraft) {
        return hasEffect(minecraft, "high")
                || hasEffect(minecraft, "lsd_trip")
                || hasEffect(minecraft, "mushroom_trip")
                || hasEffect(minecraft, "meth_rush")
                || hasEffect(minecraft, "cocaine_rush")
                || hasEffect(minecraft, "ketamine_dissociation")
                || hasEffect(minecraft, "nitrous_rush");
    }

    private static boolean hasEffect(Minecraft minecraft, String overlay) {
        return getOverlayEffect(minecraft, overlay) != null;
    }

    private static MobEffectInstance getOverlayEffect(Minecraft minecraft, String overlay) {
        TripAPI.OverlayCallback callback = TripAPI.OVERLAYS.get(overlay);
        return minecraft.player == null || callback == null ? null : callback.getEffect(minecraft.player);
    }

    private static void drawCategoryEffects(Minecraft minecraft, GuiGraphicsExtractor graphics,
                                            int width, int height, double time) {
        float lsd = markerIntensity(minecraft, TripKind.LSD, "lsd_trip");
        if (lsd > 0.0F) {
            drawLsdPrismField(graphics, width, height, time, lsd);
        }

        float mushrooms = markerIntensity(minecraft, TripKind.MUSHROOMS, "mushroom_trip");
        if (mushrooms > 0.0F) {
            drawMyceliumLattice(graphics, width, height, time, mushrooms);
            drawMushroomSpores(graphics, width, height, time, mushrooms);
        }

        float meth = markerIntensity(minecraft, TripKind.METH, "meth_rush");
        if (meth > 0.0F) {
            drawBlueSwirl(graphics, width, height, time, meth);
        }

        float mdma = mdmaIntensity(minecraft) * (float) TripAPI.getOverlayIntensityMultiplier("mdma");
        if (mdma > 0.0F) {
            drawMdmaTunnel(graphics, width, height, time, mdma);
        }

        float ketamine = markerIntensity(minecraft, TripKind.KETAMINE, "ketamine_dissociation");
        if (ketamine > 0.0F) {
            drawMonochromeTunnel(graphics, width, height, time, ketamine);
        }

        float nitrous = markerIntensity(minecraft, TripKind.NITROUS, "nitrous_rush");
        if (nitrous > 0.0F) {
            drawNitrousBlackout(graphics, width, height, time, nitrous);
        }

        float cigarette = cigaretteIntensity(minecraft);
        if (cigarette > 0.0F) {
            drawCigaretteSmoke(graphics, width, height, time, cigarette);
        }

    }

    private static float cigaretteIntensity(Minecraft minecraft) {
        TripAPI.OverlayCallback callback = TripAPI.OVERLAYS.get("cigarette");
        return minecraft.player != null && callback != null && callback.isActive(minecraft.player)
                ? (float) TripAPI.getOverlayIntensityMultiplier("cigarette") : 0.0F;
    }

    private static void drawCigaretteSmoke(GuiGraphicsExtractor graphics, int width, int height,
                                           double time, float strength) {
        graphics.fill(0, 0, width, height, withAlpha(0x66716D, Math.round(strength * 16.0F)));
        int depth = Math.max(22, Math.min(width, height) / 6);
        for (int wisp = 0; wisp < 28; wisp++) {
            double phase = time * (0.36 + (wisp % 5) * 0.07) + wisp * 1.37;
            boolean right = (wisp & 1) != 0;
            int side = right ? width : 0;
            int x = side + (int) (Math.sin(phase) * depth * 0.7) + (right ? -6 : 6);
            int y = Math.floorMod((int) (wisp * 43 - time * (7.0 + strength * 11.0)), Math.max(1, height));
            int size = 2 + wisp % 4;
            int alpha = Math.round(18.0F + strength * 44.0F);
            int smoke = withAlpha(0xC7D0CC, alpha);
            graphics.fill(x - size, y - size, x + size + 1, y + size + 1, smoke);
            graphics.fill(x - size * 2, y, x + size * 2, y + 1, withAlpha(0xE3E8E6, alpha / 2));
        }
    }

    private static float markerIntensity(Minecraft minecraft, TripKind kind, String overlay) {
        return markerIntensity(minecraft, kind, getOverlayEffect(minecraft, overlay))
                * (float) TripAPI.getOverlayIntensityMultiplier(overlay);
    }

    private static float markerIntensity(Minecraft minecraft, TripKind kind, MobEffectInstance instance) {
        if (minecraft.player == null) {
            RAMPS.remove(kind);
            return 0.0F;
        }
        if (instance == null) {
            RAMPS.remove(kind);
            return 0.0F;
        }

        long now = System.nanoTime();
        RampState ramp = RAMPS.get(kind);
        int remaining = instance.getDuration();
        if (ramp == null || remaining > ramp.lastRemainingTicks + 20) {
            float initialIntensity = kind == TripKind.COCAINE ? 0.0F : 0.10F + RANDOM.nextFloat() * 0.40F;
            ramp = new RampState(now, initialIntensity, remaining);
            RAMPS.put(kind, ramp);
        }
        ramp.lastRemainingTicks = remaining;

        long elapsed = Math.max(0L, now - ramp.startedAt);
        return rampedIntensity(elapsed, ramp.startIntensity);
    }

    private static float mdmaIntensity(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.level == null) {
            mdmaSignalAt = 0L;
            mdmaStartedAt = 0L;
            return 0.0F;
        }

        long now = System.nanoTime();
        MobEffectInstance high = getOverlayEffect(minecraft, "high");
        if (high == null) {
            mdmaStartedAt = 0L;
            if (mdmaSignalAt == 0L || now - mdmaSignalAt > MDMA_SIGNAL_TIMEOUT_NANOS) {
                mdmaSignalAt = 0L;
            }
            return 0.0F;
        }
        if (mdmaStartedAt == 0L) {
            if (mdmaSignalAt == 0L) {
                return 0.0F;
            }
            mdmaStartedAt = now;
            mdmaSignalAt = 0L;
        }

        long elapsed = Math.max(0L, now - mdmaStartedAt);
        return rampedIntensity(elapsed, 0.0F);
    }

    private static float rampedIntensity(long elapsed, float startIntensity) {
        long totalNanos = TripAPI.getOverlayDurationSeconds() * 1_000_000_000L;
        long rampNanos = Math.max(1L, totalNanos * 2 / 3);
        long fadeNanos = Math.max(1L, totalNanos / 9);
        float progress = Math.min(1.0F, elapsed / (float) rampNanos);
        float rising = startIntensity + (1.0F - startIntensity) * smoothStep(progress);
        float fade = Math.min(1.0F, Math.max(0.0F, (totalNanos - elapsed) / (float) fadeNanos));
        return rising * fade;
    }

    private static void drawNitrousBlackout(GuiGraphicsExtractor graphics, int width, int height,
                                            double time, float strength) {
        int alpha = Math.round(250.0F * strength);
        graphics.fill(0, 0, width, height, withAlpha(0x02050A, alpha));
        int glintAlpha = Math.round(16.0F + 52.0F * strength);
        int step = Math.max(32, Math.min(width, height) / 6);
        for (int x = 0; x < width; x += step) {
            double wave = Math.sin(x * 0.026 + time * (1.3 + strength * 2.0));
            int y = (int) (height * (0.5 + 0.36 * wave));
            graphics.fill(x, y, Math.min(width, x + step / 2), y + 2,
                    withAlpha(0xB8DDF0, glintAlpha));
        }
    }

    private static void drawMushroomSpores(GuiGraphicsExtractor graphics, int width, int height,
                                           double time, float strength) {
        int spores = 108;
        for (int spore = 0; spore < spores; spore++) {
            double seed = spore * 2.399963229728653;
            double orbit = (0.14 + (spore % 9) * 0.045) * Math.min(width, height);
            double angle = seed + time * (spore % 2 == 0 ? 0.34 : -0.27);
            double drift = Math.sin(time * 0.73 + spore) * 14.0;
            int x = (int) (width * 0.5 + Math.cos(angle) * orbit + drift);
            int y = (int) (height * 0.5 + Math.sin(angle * 1.12) * orbit * 0.70 - drift * 0.45);
            float hue = (float) (spore / (double) spores + time * 0.05);
            float shimmer = 0.72F + 0.28F * (float) Math.sin(time * 1.8 + spore * 0.7);
            int alpha = Math.round((34.0F + strength * 96.0F) * shimmer);
            int size = 2 + spore % 3;
            int color = hsv(hue, 0.88F, 1.0F);
            graphics.fill(x - size * 2, y - 1, x + size * 2 + 1, y + 2, withAlpha(color, alpha / 2));
            graphics.fill(x - size, y - size, x + size + 1, y + size + 1, withAlpha(color, alpha));
            graphics.fill(x - 1, y - 1, x + 2, y + 2, withAlpha(0xFFFFFF, Math.min(220, alpha * 2)));
        }
    }

    private static void drawMyceliumLattice(GuiGraphicsExtractor graphics, int width, int height,
                                            double time, float strength) {
        int step = Math.max(12, Math.min(width, height) / 44);
        double centerX = width * 0.5;
        double centerY = height * 0.5;
        for (int y = 0; y < height; y += step) {
            for (int x = 0; x < width; x += step) {
                double dx = x - centerX;
                double dy = y - centerY;
                double warpX = Math.sin(dy * 0.018 + time * 0.72) * 21.0;
                double warpY = Math.cos(dx * 0.016 - time * 0.58) * 17.0;
                double vein = Math.abs(Math.sin((x + warpX) * 0.047)
                        * Math.cos((y + warpY) * 0.052 + time * 0.35));
                float hue = (float) (0.44 + vein * 0.42 + Math.sin(time * 0.18 + dx * 0.002) * 0.08);
                int alpha = Math.round((10.0F + 77.0F * strength) * (0.28F + 0.72F * (float) vein));
                graphics.fill(x, y, Math.min(width, x + step), Math.min(height, y + step),
                        withAlpha(hsv(hue, 0.78F, 1.0F), alpha));
            }
        }
    }

    private static void drawBlueSwirl(GuiGraphicsExtractor graphics, int width, int height,
                                      double time, float strength) {
        double centerX = width * 0.5;
        double centerY = height * 0.5;
        double maxDistance = Math.hypot(width, height) * 0.55;
        int streaks = 74;
        for (int streak = 0; streak < streaks; streak++) {
            double angle = Math.PI * 2.0 * streak / streaks;
            double directionX = Math.cos(angle);
            double directionY = Math.sin(angle);
            double offset = (time * (0.22 + strength * 0.62) + streak * 0.137) % 1.0;
            int segments = 10 + Math.round(strength * 8.0F);
            for (int segment = 0; segment < segments; segment++) {
                double fraction = (segment / (double) segments + offset) % 1.0;
                double distance = fraction * maxDistance;
                double bend = Math.sin(time * 0.7 + distance * 0.009 + streak) * (4.0 + strength * 18.0);
                int x = (int) Math.round(centerX + directionX * distance - directionY * bend);
                int y = (int) Math.round(centerY + directionY * distance + directionX * bend);
                int size = 1 + Math.round((float) fraction * strength * 3.0F);
                int alpha = Math.round((26.0F + strength * 138.0F) * (1.0F - (float) fraction * 0.45F));
                int color = segment % 4 == 0 ? 0xD6F8FF : segment % 2 == 0 ? 0x33AFFF : 0x4568FF;
                graphics.fill(x - size, y - size, x + size + 1, y + size + 1,
                        withAlpha(color, alpha));
            }
        }
    }

    private static void drawMdmaTunnel(GuiGraphicsExtractor graphics, int width, int height,
                                       double time, float strength) {
        double centerX = width * 0.5;
        double centerY = height * 0.5;
        double maxDistance = Math.hypot(width, height) * 0.58;
        int rays = 56 + Math.round(strength * 48.0F);
        int pointsPerRay = 12 + Math.round(strength * 14.0F);
        int[] colors = {0x2428FF, 0x7130FF, 0xD51BFF, 0xFF168B, 0xFFE638, 0x12D9FF};

        float blinding = smoothStep((strength - 0.58F) / 0.42F);
        float hue = (float) (time * 0.035);
        graphics.fill(0, 0, width, height,
                withAlpha(hsv(hue, 0.96F, 1.0F), Math.round(28.0F + strength * 82.0F)));
        for (int ray = 0; ray < rays; ray++) {
            double angle = Math.PI * 2.0 * ray / rays + Math.sin(time * 0.55 + ray * 0.4) * 0.035;
            double directionX = Math.cos(angle);
            double directionY = Math.sin(angle);
            double offset = (time * (0.18 + strength * 0.72) + ray * 0.071) % 1.0;
            int color = colors[ray % colors.length];

            for (int point = 0; point < pointsPerRay; point++) {
                double fraction = (point / (double) pointsPerRay + offset) % 1.0;
                double distance = 8.0 + fraction * maxDistance;
                double shimmer = 0.45 + 0.55 * (0.5 + 0.5 * Math.sin(time * 4.0 - fraction * 15.0 + ray));
                int x = (int) Math.round(centerX + directionX * distance);
                int y = (int) Math.round(centerY + directionY * distance);
                int size = 1 + Math.round((float) fraction * strength * 5.0F);
                int alpha = Math.round((24.0F + strength * 150.0F * (float) shimmer)
                        * (1.0F - (float) fraction * 0.2F));
                graphics.fill(x - size, y - size, x + size + 1, y + size + 1, withAlpha(color, alpha));
                if (point % 3 == 0) {
                    int glintSize = 1 + Math.round(strength * 2.0F);
                    graphics.fill(x - glintSize, y - glintSize, x + glintSize + 1, y + glintSize + 1,
                            withAlpha(0xFFFFFF, Math.round(alpha * 0.82F)));
                }
            }
        }

        int pulse = Math.round(4.0F + 10.0F * strength * (0.5F + 0.5F * (float) Math.sin(time * 1.2)));
        graphics.fill((int) centerX - pulse * 3, (int) centerY - pulse * 2,
                (int) centerX + pulse * 3, (int) centerY + pulse * 2,
                withAlpha(0xE11CFF, Math.round(strength * 90.0F)));
        graphics.fill((int) centerX - pulse, (int) centerY - pulse,
                (int) centerX + pulse, (int) centerY + pulse,
                withAlpha(0xFFFFFF, Math.round(strength * 150.0F)));
        if (blinding > 0.0F) {
            graphics.fill(0, 0, width, height, withAlpha(0xFFFFFF, Math.round(blinding * 220.0F)));
        }
    }

    private static void drawMonochromeTunnel(GuiGraphicsExtractor graphics, int width, int height,
                                              double time, float strength) {
        graphics.fill(0, 0, width, height, withAlpha(0xB9C3C8, Math.round(strength * 88.0F)));
        int depth = Math.max(30, Math.min(width, height) / 2);
        int stride = Math.max(6, depth / 10);
        for (int distance = 0; distance < depth; distance += stride) {
            float edge = 1.0F - distance / (float) depth;
            int alpha = Math.round(strength * 54.0F * edge);
            int color = withAlpha((distance / stride & 1) == 0 ? 0x08090B : 0xE7EBED, alpha);
            int thickness = Math.min(stride, depth - distance);
            graphics.fill(distance, 0, distance + thickness, height, color);
            graphics.fill(width - distance - thickness, 0, width - distance, height, color);
            graphics.fill(0, distance, width, distance + thickness, color);
            graphics.fill(0, height - distance - thickness, width, height - distance, color);
        }

        double pulse = 0.72 + 0.28 * Math.sin(time * 1.7);
        int ringCount = 7;
        for (int ring = 0; ring < ringCount; ring++) {
            int radius = (ring + 1) * Math.max(5, Math.min(width, height) / 23);
            int alpha = Math.round(strength * 42.0F * (float) pulse);
            for (int segment = 0; segment < 96; segment++) {
                double angle = Math.PI * 2.0 * segment / 96.0 + time * 0.16;
                int x = (int) (width * 0.5 + Math.cos(angle) * radius);
                int y = (int) (height * 0.5 + Math.sin(angle) * radius * 0.72);
                int color = (segment / 8 & 1) == 0 ? 0xF0F2F3 : 0x151719;
                graphics.fill(x, y, x + 2, y + 2, withAlpha(color, alpha));
            }
        }
    }

    private static void drawLsdPrismField(GuiGraphicsExtractor graphics, int width, int height,
                                          double time, float strength) {
        int step = Math.max(8, Math.min(width, height) / 42);
        double centerX = width * 0.5;
        double centerY = height * 0.5;
        for (int y = 0; y < height; y += step) {
            for (int x = 0; x < width; x += step) {
                double dx = x - centerX;
                double dy = y - centerY;
                double angle = Math.atan2(dy, dx);
                double radius = Math.hypot(dx, dy);
                double prism = 0.5 + 0.5 * Math.sin(angle * 5.0 + radius * 0.035 - time * 0.9);
                float hue = (float) (angle / (Math.PI * 2.0) + radius * 0.0025 + time * 0.065 + prism * 0.38);
                int alpha = Math.round((18.0F + strength * 78.0F) * (0.30F + 0.70F * (float) prism));
                graphics.fill(x, y, Math.min(width, x + step), Math.min(height, y + step),
                        withAlpha(hsv(hue, 0.92F, 1.0F), alpha));
            }
        }
    }


    private static float smoothStep(float value) {
        float x = Math.max(0.0F, Math.min(1.0F, value));
        return x * x * (3.0F - 2.0F * x);
    }

    private static int withAlpha(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0x00FFFFFF);
    }

    private static int hsv(float hue, float saturation, float value) {
        float normalizedHue = hue - (float) Math.floor(hue);
        float h = normalizedHue * 6.0F;
        int sector = (int) h;
        float fraction = h - sector;
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - fraction * saturation);
        float t = value * (1.0F - (1.0F - fraction) * saturation);
        float red;
        float green;
        float blue;
        switch (sector % 6) {
            case 0 -> { red = value; green = t; blue = p; }
            case 1 -> { red = q; green = value; blue = p; }
            case 2 -> { red = p; green = value; blue = t; }
            case 3 -> { red = p; green = q; blue = value; }
            case 4 -> { red = t; green = p; blue = value; }
            default -> { red = value; green = p; blue = q; }
        }
        return ((int) (red * 255) << 16) | ((int) (green * 255) << 8) | (int) (blue * 255);
    }

    private enum TripKind {
        LSD,
        MUSHROOMS,
        METH,
        COCAINE,
        KETAMINE,
        NITROUS
    }

    private static final class RampState {
        private final long startedAt;
        private final float startIntensity;
        private int lastRemainingTicks;

        private RampState(long startedAt, float startIntensity, int lastRemainingTicks) {
            this.startedAt = startedAt;
            this.startIntensity = startIntensity;
            this.lastRemainingTicks = lastRemainingTicks;
        }
    }
}
