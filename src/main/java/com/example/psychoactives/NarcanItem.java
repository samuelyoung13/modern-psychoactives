package com.example.psychoactives;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

public final class NarcanItem extends Item {
    public NarcanItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            clearDrugEffects(player);
            if (!player.getAbilities().instabuild) {
                player.getItemInHand(hand).shrink(1);
            }
        }
        return InteractionResult.CONSUME;
    }

    private static void clearDrugEffects(Player player) {
        if (ModConfigs.COMMON.narcanClearsVanillaEffects.get()) {
            player.removeAllEffects();
            return;
        }
        for (RegistryObject<MobEffect> effect : List.of(
                ModEffects.HIGH,
                ModEffects.LSD_TRIP,
                ModEffects.MUSHROOM_TRIP,
                ModEffects.METH_RUSH,
                ModEffects.COCAINE_RUSH,
                ModEffects.KETAMINE_DISSOCIATION,
                ModEffects.NITROUS_RUSH)) {
            player.removeEffect(effect.getHolder().orElseThrow());
        }
        for (Holder<MobEffect> effect : List.of(
                MobEffects.SLOWNESS,
                MobEffects.POISON,
                MobEffects.SPEED,
                MobEffects.REGENERATION,
                MobEffects.JUMP_BOOST,
                MobEffects.NIGHT_VISION,
                MobEffects.BLINDNESS)) {
            player.removeEffect(effect);
        }
    }
}