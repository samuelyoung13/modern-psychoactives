package org.example.lsdtrip.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.example.lsdtrip.client.TripOverlay;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class TripCameraMixin {
    @Shadow @Final private Quaternionf rotation;
    @Shadow private Entity entity;

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float lsdtrip$offsetYaw(float yaw) {
        float strength = lsdtrip$cameraIntensity();
        if (strength <= 0.0F) {
            return yaw;
        }

        double time = System.nanoTime() / 1_000_000_000.0;
        float sideTilt = (float) Math.sin(time * 0.29 + Math.cos(time * 0.17) * 0.5);
        return yaw + sideTilt * (0.1F + strength * 3.8F);
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float lsdtrip$offsetPitch(float pitch) {
        float strength = lsdtrip$cameraIntensity();
        if (strength <= 0.0F) {
            return pitch;
        }

        double time = System.nanoTime() / 1_000_000_000.0;
        return pitch + (float) Math.cos(time * 0.37) * (0.1F + strength * 2.4F);
    }

    @Inject(method = "setRotation(FF)V", at = @At("TAIL"))
    private void lsdtrip$tiltCamera(float yaw, float pitch, CallbackInfo callbackInfo) {
        float strength = lsdtrip$cameraIntensity();
        if (strength <= 0.0F) {
            return;
        }

        double time = System.nanoTime() / 1_000_000_000.0;
        float slowRock = (float) Math.sin(time * 0.43 + Math.sin(time * 0.13) * 0.7);
        this.rotation.rotateZ((float) Math.toRadians(slowRock * (0.25F + strength * 13.0F)));
    }

    private float lsdtrip$cameraIntensity() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || this.entity != minecraft.player) {
            return 0.0F;
        }
        return TripOverlay.cocaineCameraIntensity(minecraft);
    }
}