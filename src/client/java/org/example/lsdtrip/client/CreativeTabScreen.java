package org.example.lsdtrip.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import org.example.lsdtrip.ModItems;

/** Left-side category filters for the Modern Psychoactives creative tab. */
public final class CreativeTabScreen {
    private static final Map<CreativeModeInventoryScreen, ScreenState> STATES = new WeakHashMap<>();
    private static final int BUTTON_WIDTH = 84;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_GAP = 2;
    private static final int GUI_WIDTH = 195;
    private static final int GUI_HEIGHT = 136;

    private CreativeTabScreen() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> onInit(screen));
    }

    private static void onInit(Screen screen) {
        if (!(screen instanceof CreativeModeInventoryScreen creativeScreen)) {
            return;
        }

        ScreenState state = new ScreenState();
        Layout layout = layout(creativeScreen);
        for (ModItems.Category category : ModItems.Category.values()) {
            int index = state.buttons.size();
            Button button = Button.builder(Component.literal(category.label()),
                            ignored -> select(creativeScreen, state, category))
                    .bounds(layout.buttonX, layout.buttonY(index), layout.buttonWidth, BUTTON_HEIGHT)
                    .build();
            button.visible = false;
            state.buttons.add(button);
            Screens.getWidgets(screen).add(button);
        }
        STATES.put(creativeScreen, state);
        ScreenEvents.afterExtract(screen).register(
                (screenArg, graphics, mouseX, mouseY, tickProgress) -> onRender(screenArg));
    }

    private static void select(CreativeModeInventoryScreen screen, ScreenState state, ModItems.Category category) {
        List<ItemStack> filtered = ModItems.displayItems(category);
        screen.getMenu().items.clear();
        screen.getMenu().items.addAll(filtered);
        screen.getMenu().scrollTo(0.0F);
        state.expected = copy(filtered);
        state.active = true;
    }

    private static void onRender(Screen screen) {
        if (!(screen instanceof CreativeModeInventoryScreen creativeScreen)) {
            return;
        }
        ScreenState state = STATES.get(creativeScreen);
        if (state == null) {
            return;
        }

        List<ItemStack> visibleItems = creativeScreen.getMenu().items;
        ModItems.Category detected = findCategory(visibleItems);
        if (detected != null) {
            state.expected = copy(visibleItems);
            state.active = true;
        } else if (state.expected == null || !sameItems(visibleItems, state.expected)) {
            state.active = false;
        }

        Layout layout = layout(creativeScreen);
        for (int index = 0; index < state.buttons.size(); index++) {
            Button button = state.buttons.get(index);
            button.setPosition(layout.buttonX, layout.buttonY(index));
            button.setSize(layout.buttonWidth, BUTTON_HEIGHT);
            button.visible = state.active && layout.visible;
        }
        // Vanilla Button widgets render their own labels; custom rendering is intentionally omitted.
    }

    private static ModItems.Category findCategory(List<ItemStack> visible) {
        for (ModItems.Category category : ModItems.Category.values()) {
            if (sameItems(visible, ModItems.displayItems(category))) {
                return category;
            }
        }
        return null;
    }

    private static List<ItemStack> copy(List<ItemStack> items) {
        List<ItemStack> result = new ArrayList<>(items.size());
        for (ItemStack item : items) {
            result.add(item.copy());
        }
        return result;
    }

    private static boolean sameItems(List<ItemStack> first, List<ItemStack> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int index = 0; index < first.size(); index++) {
            if (first.get(index).getItem() != second.get(index).getItem()) {
                return false;
            }
        }
        return true;
    }

    private static Layout layout(CreativeModeInventoryScreen screen) {
        int guiLeft = (screen.width - GUI_WIDTH) / 2;
        int guiTop = (screen.height - GUI_HEIGHT) / 2;
        int buttonWidth = Math.max(0, Math.min(BUTTON_WIDTH, guiLeft - 8));
        int buttonX = guiLeft - buttonWidth - 4;
        boolean fitsLeft = buttonWidth >= 44 && buttonX >= 0;
        return new Layout(buttonX, guiTop + 6, buttonWidth, fitsLeft);
    }

    private static final class ScreenState {
        private final List<Button> buttons = new ArrayList<>();
        private List<ItemStack> expected;
        private boolean active;
    }

    private record Layout(int buttonX, int buttonY, int buttonWidth, boolean visible) {
        private int buttonY(int index) {
            return buttonY + index * (BUTTON_HEIGHT + BUTTON_GAP);
        }
    }
}
