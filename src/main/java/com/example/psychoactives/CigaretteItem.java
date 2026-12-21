package com.example.psychoactives;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class CigaretteItem extends Item {
    private static final int USE_DURATION = 72_000;
    private static final int SMOKE_INTERVAL = 5;

    public CigaretteItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity user) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int ticksRemaining) {
        if (ticksRemaining % SMOKE_INTERVAL == 0 && level instanceof ServerLevel serverLevel
                && livingEntity instanceof Player player) {
            Vec3 look = player.getLookAngle();
            double x = player.getX() + look.x * 0.35;
            double y = player.getEyeY() - 0.12 + look.y * 0.35;
            double z = player.getZ() + look.z * 0.35;
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    x, y, z, 1, 0.01, 0.01, 0.01, 0.01);
        }
    }

    @Override
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity entity, int remainingTime) {
        if (!level.isClientSide() && entity instanceof Player player) {
            float damage = ModConfigs.COMMON.cigaretteReleaseDamage.get().floatValue();
            if (damage > 0.0F) {
                player.hurt(player.damageSources().generic(), damage);
            }
            return true;
        }
        return false;
    }
}