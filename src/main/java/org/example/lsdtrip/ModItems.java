package org.example.lsdtrip;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public enum Category {
        ALL("All"),
        HALLUCINOGENS("Hallucinogens"),
        STIMULANTS("Stimulants"),
        DISSOCIATIVES("Dissociatives");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LsdTripMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LsdTripMod.MOD_ID);

    public static final DeferredItem<Item> LSD_TAB = ITEMS.registerItem("lsd_tab", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.LSD_TRIP, 20 * 90),
            effect(MobEffects.SLOWNESS, 20 * 14, 0),
            new MobEffectInstance(MobEffects.POISON, 20 * 6, 0, false, true, true)));
    public static final DeferredItem<Item> MAGIC_MUSHROOMS = ITEMS.registerItem("magic_mushrooms", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.MUSHROOM_TRIP, 20 * 90),
            effect(MobEffects.POISON, 20 * 8, 0)));
    public static final DeferredItem<CigaretteItem> NICTOTINE = ITEMS.registerItem("nictotine", CigaretteItem::new);
    public static final DeferredItem<Item> MDMA = ITEMS.registerItem("mdma", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            effect(MobEffects.SPEED, 20 * 35, 1),
            effect(MobEffects.REGENERATION, 20 * 12, 0)));
    public static final DeferredItem<Item> METH = ITEMS.registerItem("meth", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.METH_RUSH, 20 * 90),
            effect(MobEffects.SPEED, 20 * 45, 5),
            effect(MobEffects.JUMP_BOOST, 20 * 45, 4)));
    public static final DeferredItem<Item> COCAINE = ITEMS.registerItem("cocaine", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.COCAINE_RUSH, 20 * 90)));
    public static final DeferredItem<Item> KETAMINE = ITEMS.registerItem("ketamine", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.KETAMINE_DISSOCIATION, 20 * 90),
            effect(MobEffects.JUMP_BOOST, 20 * 40, 3),
            effect(MobEffects.NIGHT_VISION, 20 * 40, 0)));
    public static final DeferredItem<Item> NITROUS_OXIDE = ITEMS.registerItem("nitrous_oxide", Item::new, properties -> edible(properties,
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.NITROUS_RUSH, 20 * 90),
            effect(MobEffects.SPEED, 20 * 10, 1),
            effect(MobEffects.BLINDNESS, 20 * 4, 0)));
    public static final DeferredItem<NarcanItem> NARCAN = ITEMS.registerItem("narcan", NarcanItem::new,
            properties -> properties.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PSYCHEDELIC_VISUALS =
            TABS.register("psychedelic_visuals", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.psychoactives.psychedelic_visuals"))
                    .icon(() -> LSD_TAB.get().getDefaultInstance())
                    .displayItems((parameters, output) -> ITEMS.getEntries()
                            .forEach(item -> output.accept(item.get())))
                    .build());

    private ModItems() {}

    private static Item.Properties edible(Item.Properties properties, MobEffectInstance... effects) {
        var consumable = Consumables.defaultFood();
        for (MobEffectInstance effect : effects) {
            consumable.onConsume(new ApplyStatusEffectsConsumeEffect(effect));
        }
        return properties.food(new FoodProperties.Builder()
                        .nutrition(0)
                        .saturationModifier(0.0F)
                        .alwaysEdible()
                        .build())
                .component(DataComponents.CONSUMABLE, consumable.build());
    }

    private static MobEffectInstance marker(DeferredHolder<MobEffect, MobEffect> effect, int duration) {
        return new MobEffectInstance(effect, duration, 0, true, false, false);
    }

    private static MobEffectInstance effect(net.minecraft.core.Holder<MobEffect> effect, int duration, int amplifier) {
        return new MobEffectInstance(effect, duration, amplifier);
    }

    public static List<ItemStack> displayItems(Category category) {
        List<DeferredHolder<Item, ? extends Item>> entries = switch (category) {
            case HALLUCINOGENS -> List.of(LSD_TAB, MAGIC_MUSHROOMS);
            case STIMULANTS -> List.of(NICTOTINE, MDMA, METH, COCAINE);
            case DISSOCIATIVES -> List.of(KETAMINE, NITROUS_OXIDE);
            case ALL -> new ArrayList<>(ITEMS.getEntries());
        };
        return entries.stream().map(item -> item.get().getDefaultInstance()).toList();
    }

    public static List<ItemStack> displayItems() {
        return displayItems(Category.ALL);
    }
}
