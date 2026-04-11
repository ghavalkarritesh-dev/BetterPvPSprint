package com.Ritesh.mixin.client;

import com.Ritesh.BetterPvPSprint;
import com.Ritesh.BetterPvPSprintClient;
import com.Ritesh.BetterPvPSprintConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(PlayerEntity.class)
public class AttackMixin {
    @Inject(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
    private void onAttack(Entity target, CallbackInfo ci) {
        if (!((Object) this instanceof ClientPlayerEntity)) return;
        BetterPvPSprint.LOGGER.info("AttackMixin fired, target: " + target.getClass().getSimpleName());
        BetterPvPSprintConfig config = BetterPvPSprintClient.getConfig();
        if (config != null && config.isSprintResetOnHit()) {
            BetterPvPSprintClient.triggerWTap();
        }
    }
}