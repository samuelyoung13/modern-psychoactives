package org.example.lsdtrip;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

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

    public static final Item LSD_TAB = register("lsd_tab", edible("lsd_tab",
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.LSD_TRIP, 20 * 90),
            effect(MobEffects.SLOWNESS, 20 * 14, 0),
            new MobEffectInstance(MobEffects.POISON, 20 * 6, 0, false, true, true)));
    public static final Item MAGIC_MUSHROOMS = register("magic_mushrooms", edible("magic_mushrooms",
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.MUSHROOM_TRIP, 20 * 90),
            effect(MobEffects.POISON, 20 * 8, 0)));
    public static final Item NICTOTINE = register("nictotine", new CigaretteItem(itemProperties("nictotine")));
    public static final Item MDMA = register("mdma", edible("mdma",
            marker(ModEffects.HIGH, 20 * 90),
            effect(MobEffects.SPEED, 20 * 35, 1),
            effect(MobEffects.REGENERATION, 20 * 12, 0)));
    public static final Item METH = register("meth", edible("meth",
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.METH_RUSH, 20 * 90),
            effect(MobEffects.SPEED, 20 * 45, 5),
            effect(MobEffects.JUMP_BOOST, 20 * 45, 4)));
    public static final Item COCAINE = register("cocaine", edible("cocaine",
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.COCAINE_RUSH, 20 * 90)));
    public static final Item KETAMINE = register("ketamine", edible("ketamine",
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.KETAMINE_DISSOCIATION, 20 * 90),
            effect(MobEffects.JUMP_BOOST, 20 * 40, 3),
            effect(MobEffects.NIGHT_VISION, 20 * 40, 0)));
    public static final Item NITROUS_OXIDE = register("nitrous_oxide", edible("nitrous_oxide",
            marker(ModEffects.HIGH, 20 * 90),
            marker(ModEffects.NITROUS_RUSH, 20 * 90),
            effect(MobEffects.SPEED, 20 * 10, 1),
            effect(MobEffects.BLINDNESS, 20 * 4, 0)));
    public static final Item NARCAN = register("narcan", new NarcanItem(
            itemProperties("narcan").component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final CreativeModeTab PSYCHEDELIC_VISUALS = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB, id("psychedelic_visuals"), FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.psychoactives.psychedelic_visuals"))
                    .icon(LSD_TAB::getDefaultInstance)
                    .displayItems((parameters, output) -> allItems().forEach(output::accept))
                    .build());

    private ModItems() {}

    public static void initialize() {}

    private static Item edible(String id, MobEffectInstance... effects) {
        var consumable = Consumables.defaultFood();
        for (MobEffectInstance effect : effects) {
            consumable.onConsume(new ApplyStatusEffectsConsumeEffect(effect));
        }
        return new Item(itemProperties(id)
                .food(new FoodProperties.Builder()
                        .nutrition(0)
                        .saturationModifier(0.0F)
                        .alwaysEdible()
                        .build())
                .component(DataComponents.CONSUMABLE, consumable.build()));
    }

    private static Item.Properties itemProperties(String id) {
        return new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(LsdTripMod.MOD_ID, id)));
    }

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, id(name), item);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(LsdTripMod.MOD_ID, path);
    }

    private static MobEffectInstance marker(Holder<MobEffect> effect, int duration) {
        return new MobEffectInstance(effect, duration, 0, true, false, false);
    }

    private static MobEffectInstance effect(net.minecraft.core.Holder<MobEffect> effect, int duration, int amplifier) {
        return new MobEffectInstance(effect, duration, amplifier);
    }

    public static List<ItemStack> displayItems(Category category) {
        List<Item> entries = switch (category) {
            case HALLUCINOGENS -> List.of(LSD_TAB, MAGIC_MUSHROOMS);
            case STIMULANTS -> List.of(NICTOTINE, MDMA, METH, COCAINE);
            case DISSOCIATIVES -> List.of(KETAMINE, NITROUS_OXIDE);
            case ALL -> allItems();
        };
        return entries.stream().map(Item::getDefaultInstance).toList();
    }

    private static List<Item> allItems() {
        return List.of(LSD_TAB, MAGIC_MUSHROOMS, NICTOTINE, MDMA, METH, COCAINE,
                KETAMINE, NITROUS_OXIDE, NARCAN);
    }

    public static List<ItemStack> displayItems() {
        return displayItems(Category.ALL);
    }
}
