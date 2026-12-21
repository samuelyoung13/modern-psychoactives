package com.example.psychoactives;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final int DEFAULT_HIGH_DURATION_TICKS = 90 * 20;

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

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LsdTripMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LsdTripMod.MOD_ID);

    public static final RegistryObject<Item> LSD_TAB = ITEMS.register("lsd_tab", () -> edible("lsd_tab",
            List.of(ModEffects.HIGH, ModEffects.LSD_TRIP),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            marker(ModEffects.LSD_TRIP, DEFAULT_HIGH_DURATION_TICKS),
            effect(MobEffects.SLOWNESS, 20 * 14, 0),
            new MobEffectInstance(MobEffects.POISON, 20 * 6, 0, false, true, true)));
    public static final RegistryObject<Item> MAGIC_MUSHROOMS = ITEMS.register("magic_mushrooms", () -> edible("magic_mushrooms",
            List.of(ModEffects.HIGH, ModEffects.MUSHROOM_TRIP),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            marker(ModEffects.MUSHROOM_TRIP, DEFAULT_HIGH_DURATION_TICKS),
            effect(MobEffects.POISON, 20 * 8, 0)));
    public static final RegistryObject<Item> NICTOTINE = ITEMS.register("nictotine",
            () -> new CigaretteItem(itemProperties("nictotine")));
    public static final RegistryObject<Item> MDMA = ITEMS.register("mdma", () -> edible("mdma",
            List.of(ModEffects.HIGH),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            effect(MobEffects.SPEED, 20 * 35, 1),
            effect(MobEffects.REGENERATION, 20 * 12, 0)));
    public static final RegistryObject<Item> METH = ITEMS.register("meth", () -> edible("meth",
            List.of(ModEffects.HIGH, ModEffects.METH_RUSH),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            marker(ModEffects.METH_RUSH, DEFAULT_HIGH_DURATION_TICKS),
            effect(MobEffects.SPEED, 20 * 45, 5),
            effect(MobEffects.JUMP_BOOST, 20 * 45, 4)));
    public static final RegistryObject<Item> COCAINE = ITEMS.register("cocaine", () -> edible("cocaine",
            List.of(ModEffects.HIGH, ModEffects.COCAINE_RUSH),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            marker(ModEffects.COCAINE_RUSH, DEFAULT_HIGH_DURATION_TICKS)));
    public static final RegistryObject<Item> KETAMINE = ITEMS.register("ketamine", () -> edible("ketamine",
            List.of(ModEffects.HIGH, ModEffects.KETAMINE_DISSOCIATION),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            marker(ModEffects.KETAMINE_DISSOCIATION, DEFAULT_HIGH_DURATION_TICKS),
            effect(MobEffects.JUMP_BOOST, 20 * 40, 3),
            effect(MobEffects.NIGHT_VISION, 20 * 40, 0)));
    public static final RegistryObject<Item> NITROUS_OXIDE = ITEMS.register("nitrous_oxide", () -> edible("nitrous_oxide",
            List.of(ModEffects.HIGH, ModEffects.NITROUS_RUSH),
            marker(ModEffects.HIGH, DEFAULT_HIGH_DURATION_TICKS),
            marker(ModEffects.NITROUS_RUSH, DEFAULT_HIGH_DURATION_TICKS),
            effect(MobEffects.SPEED, 20 * 10, 1),
            effect(MobEffects.BLINDNESS, 20 * 4, 0)));
    public static final RegistryObject<Item> NARCAN = ITEMS.register("narcan", () -> new NarcanItem(
            itemProperties("narcan").component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final RegistryObject<CreativeModeTab> PSYCHEDELIC_VISUALS =
            TABS.register("psychedelic_visuals", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.psychoactives.psychedelic_visuals"))
                    .icon(() -> LSD_TAB.get().getDefaultInstance())
                    .displayItems((parameters, output) -> ITEMS.getEntries()
                            .forEach(item -> output.accept(item.get())))
                    .build());

    private ModItems() {}

    private static Item edible(String id, List<RegistryObject<MobEffect>> durationEffects,
            MobEffectInstance... effects) {
        var consumable = Consumables.defaultFood();
        for (MobEffectInstance effect : effects) {
            consumable.onConsume(new ApplyStatusEffectsConsumeEffect(effect));
        }
        List<Holder<MobEffect>> durationEffectHolders = durationEffects.stream()
                .map(effect -> effect.getHolder().orElseThrow())
                .toList();
        return new ConfigurableDurationItem(itemProperties(id)
                .food(new FoodProperties.Builder()
                        .nutrition(0)
                        .saturationModifier(0.0F)
                        .alwaysEdible()
                        .build())
                .component(DataComponents.CONSUMABLE, consumable.build()), durationEffectHolders);
    }

    private static Item.Properties itemProperties(String id) {
        return new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(LsdTripMod.MOD_ID, id)));
    }

    private static MobEffectInstance marker(RegistryObject<MobEffect> effect, int duration) {
        return new MobEffectInstance(effect.getHolder().orElseThrow(), duration, 0, true, false, false);
    }

    private static MobEffectInstance effect(net.minecraft.core.Holder<MobEffect> effect, int duration, int amplifier) {
        return new MobEffectInstance(effect, duration, amplifier);
    }

    private static final class ConfigurableDurationItem extends Item {
        private final List<Holder<MobEffect>> durationEffects;

        private ConfigurableDurationItem(Item.Properties properties, List<Holder<MobEffect>> durationEffects) {
            super(properties);
            this.durationEffects = List.copyOf(durationEffects);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            ItemStack result = super.finishUsingItem(stack, level, entity);
            if (!level.isClientSide()) {
                int duration = ModConfigs.COMMON.highDurationSeconds.get() * 20;
                for (Holder<MobEffect> effect : durationEffects) {
                    MobEffectInstance activeEffect = entity.getEffect(effect);
                    if (activeEffect != null) {
                        entity.removeEffect(effect);
                        entity.addEffect(new MobEffectInstance(effect, duration, activeEffect.getAmplifier(),
                                activeEffect.isAmbient(), activeEffect.isVisible(), activeEffect.showIcon()));
                    }
                }
            }
            return result;
        }
    }

    public static List<ItemStack> displayItems(Category category) {
        List<RegistryObject<Item>> entries = switch (category) {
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
