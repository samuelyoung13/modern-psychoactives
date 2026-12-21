package com.example.psychoactives.client;

import java.util.Locale;
import java.util.function.DoubleConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.example.psychoactives.ModConfigs;

public final class PsychoactivesConfigScreen extends Screen {
    private static final int DEFAULT_DURATION_SECONDS = 90;
    private final Screen lastScreen;

    private double overlayIntensityMultiplier;
    private boolean enableCameraRocking;
    private double cameraRockingMultiplier;
    private int highDurationSeconds;
    private double cigaretteReleaseDamage;
    private boolean narcanClearsVanillaEffects;

    public PsychoactivesConfigScreen(Screen lastScreen) {
        super(Component.literal("Modern Psychoactives Config"));
        this.lastScreen = lastScreen;
        overlayIntensityMultiplier = ModConfigs.CLIENT.overlayIntensityMultiplier.get();
        enableCameraRocking = ModConfigs.CLIENT.enableCameraRocking.get();
        cameraRockingMultiplier = ModConfigs.CLIENT.cameraRockingMultiplier.get();
        highDurationSeconds = ModConfigs.COMMON.highDurationSeconds.get();
        cigaretteReleaseDamage = ModConfigs.COMMON.cigaretteReleaseDamage.get();
        narcanClearsVanillaEffects = ModConfigs.COMMON.narcanClearsVanillaEffects.get();
    }

    @Override
    protected void init() {
        int columnWidth = (width - 64) / 2;
        int leftColumn = 24;
        int rightColumn = leftColumn + columnWidth + 16;
        int firstRow = 44;
        int rowSpacing = 56;

        addRenderableWidget(slider(leftColumn, firstRow + 12, columnWidth,
                0.0, 2.0, overlayIntensityMultiplier, value -> overlayIntensityMultiplier = value));
        addRenderableWidget(toggle(rightColumn, firstRow + 12, columnWidth,
                enableCameraRocking, value -> enableCameraRocking = value));

        addRenderableWidget(slider(leftColumn, firstRow + rowSpacing + 12, columnWidth,
                0.0, 2.0, cameraRockingMultiplier, value -> cameraRockingMultiplier = value));
        addRenderableWidget(slider(rightColumn, firstRow + rowSpacing + 12, columnWidth,
                5.0, 600.0, highDurationSeconds, value -> highDurationSeconds = (int) Math.round(value)));

        addRenderableWidget(slider(leftColumn, firstRow + rowSpacing * 2 + 12, columnWidth,
                0.0, 20.0, cigaretteReleaseDamage,
                value -> cigaretteReleaseDamage = Math.round(value * 10.0) / 10.0));
        addRenderableWidget(toggle(rightColumn, firstRow + rowSpacing * 2 + 12, columnWidth,
                narcanClearsVanillaEffects, value -> narcanClearsVanillaEffects = value));

        int buttonsY = height - 28;
        addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), button -> resetDefaults())
                .bounds(width / 2 - 112, buttonsY, 112, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> saveAndClose())
                .bounds(width / 2 + 8, buttonsY, 80, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xC0101010);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(font, title, width / 2, 16, 0xFFFFFFFF);
        int columnWidth = (width - 64) / 2;
        int leftColumn = 24;
        int rightColumn = leftColumn + columnWidth + 16;
        int firstRow = 44;
        int rowSpacing = 56;
        drawSettingLabel(graphics, "Overlay Intensity", String.format(Locale.ROOT, "%.2f", overlayIntensityMultiplier),
                leftColumn, firstRow, columnWidth);
        graphics.text(font, "Camera Rocking", rightColumn, firstRow, 0xFFFFFFFF);
        drawSettingLabel(graphics, "Camera Rocking Multiplier",
                String.format(Locale.ROOT, "%.2f", cameraRockingMultiplier), leftColumn,
                firstRow + rowSpacing, columnWidth);
        drawSettingLabel(graphics, "High Duration", highDurationSeconds + " seconds", rightColumn,
                firstRow + rowSpacing, columnWidth);
        drawSettingLabel(graphics, "Cigarette Release Damage",
                String.format(Locale.ROOT, "%.1f", cigaretteReleaseDamage), leftColumn,
                firstRow + rowSpacing * 2, columnWidth);
        graphics.text(font, "Narcan Clears Vanilla Effects", rightColumn, firstRow + rowSpacing * 2, 0xFFFFFFFF);
    }

    private void drawSettingLabel(GuiGraphicsExtractor graphics, String label, String value, int x, int y,
            int columnWidth) {
        graphics.text(font, label, x, y, 0xFFFFFFFF);
        graphics.text(font, value, x + columnWidth - font.width(value), y, 0xFFFFFFFF);
    }

    private AbstractSliderButton slider(int x, int y, int width, double minimum, double maximum,
            double initialValue, DoubleConsumer onChange) {
        double normalizedValue = (initialValue - minimum) / (maximum - minimum);
        return new AbstractSliderButton(x, y, width, 20, Component.empty(), normalizedValue) {
            @Override
            protected void updateMessage() {
                setMessage(Component.empty());
            }

            @Override
            protected void applyValue() {
                onChange.accept(sliderValue(this.value, minimum, maximum));
                updateMessage();
            }
        };
    }

    private double sliderValue(double normalizedValue, double minimum, double maximum) {
        return minimum + normalizedValue * (maximum - minimum);
    }

    private Button toggle(int x, int y, int width, boolean initialValue,
            java.util.function.Consumer<Boolean> onChange) {
        boolean[] currentValue = {initialValue};
        return Button.builder(toggleMessage(currentValue[0]), button -> {
            currentValue[0] = !currentValue[0];
            onChange.accept(currentValue[0]);
            button.setMessage(toggleMessage(currentValue[0]));
        }).bounds(x, y, width, 20).build();
    }

    private Component toggleMessage(boolean value) {
        return Component.literal(value ? "ON" : "OFF");
    }

    private void resetDefaults() {
        overlayIntensityMultiplier = 1.0;
        enableCameraRocking = true;
        cameraRockingMultiplier = 1.0;
        highDurationSeconds = DEFAULT_DURATION_SECONDS;
        cigaretteReleaseDamage = 1.0;
        narcanClearsVanillaEffects = false;
        rebuildWidgets();
    }

    private void saveAndClose() {
        ModConfigs.CLIENT.overlayIntensityMultiplier.set(overlayIntensityMultiplier);
        ModConfigs.CLIENT.enableCameraRocking.set(enableCameraRocking);
        ModConfigs.CLIENT.cameraRockingMultiplier.set(cameraRockingMultiplier);
        ModConfigs.COMMON.highDurationSeconds.set(highDurationSeconds);
        ModConfigs.COMMON.cigaretteReleaseDamage.set(cigaretteReleaseDamage);
        ModConfigs.COMMON.narcanClearsVanillaEffects.set(narcanClearsVanillaEffects);
        ModConfigs.CLIENT_SPEC.save();
        ModConfigs.COMMON_SPEC.save();
        Minecraft.getInstance().setScreenAndShow(lastScreen);
    }
}