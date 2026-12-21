package org.example.lsdtrip.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ScreenEvent;
import org.example.lsdtrip.TripAPI;

/** Left-side filters for creative inventory tabs. */
public final class CreativeTabScreen {
    private static final Map<CreativeModeInventoryScreen, ScreenState> STATES = new WeakHashMap<>();
    private static final int BUTTON_WIDTH = 84;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_GAP = 2;

    private CreativeTabScreen() {}

    public static void register() {
        ScreenEvent.Init.Post.BUS.addListener(CreativeTabScreen::onInit);
        ScreenEvent.Render.Post.BUS.addListener(CreativeTabScreen::onRender);
    }

    private static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) {
            return;
        }

        ScreenState state = new ScreenState();
        Layout layout = layout(screen);
        for (String category : TripAPI.TAB_FILTERS.keySet()) {
            int index = state.buttons.size();
            Button button = Button.builder(Component.literal(category), ignored -> select(screen, state, category))
                    .pos(layout.buttonX, layout.buttonY(index))
                    .size(layout.buttonWidth, BUTTON_HEIGHT)
                    .build();
            button.visible = false;
            state.buttons.add(button);
            event.addListener(button);
        }
        STATES.put(screen, state);
    }

    private static void select(CreativeModeInventoryScreen screen, ScreenState state, String category) {
        Supplier<List<ItemStack>> filter = TripAPI.TAB_FILTERS.get(category);
        if (filter == null) {
            return;
        }
        List<ItemStack> filtered = filter.get();
        screen.getMenu().items.clear();
        screen.getMenu().items.addAll(filtered);
        screen.getMenu().scrollTo(0.0F);
        state.expected = copy(filtered);
        state.active = true;
    }

    private static void onRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) {
            return;
        }
        ScreenState state = STATES.get(screen);
        if (state == null) {
            return;
        }

        List<ItemStack> visibleItems = screen.getMenu().items;
        String detected = findCategory(visibleItems);
        if (detected != null) {
            state.expected = copy(visibleItems);
            state.active = true;
        } else if (state.expected == null || !sameItems(visibleItems, state.expected)) {
            state.active = false;
        }

        Layout layout = layout(screen);
        for (int index = 0; index < state.buttons.size(); index++) {
            Button button = state.buttons.get(index);
            button.setPosition(layout.buttonX, layout.buttonY(index));
            button.setSize(layout.buttonWidth, BUTTON_HEIGHT);
            button.visible = state.active && layout.visible;
        }
        // Vanilla Button widgets render their own labels; custom rendering is intentionally omitted.
    }

    private static String findCategory(List<ItemStack> visible) {
        for (Map.Entry<String, Supplier<List<ItemStack>>> filter : TripAPI.TAB_FILTERS.entrySet()) {
            if (sameItems(visible, filter.getValue().get())) {
                return filter.getKey();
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
        int guiLeft = screen.getGuiLeft();
        int guiTop = screen.getGuiTop();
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
