package com.Ritesh.mixin.client;

import com.Ritesh.BetterPvPSprint;
import com.Ritesh.BetterPvPSprintClient;
import com.Ritesh.BetterPvPSprintConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class AttackMixin {
    @Inject(method = "attack(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void onAttack(Entity target, CallbackInfo ci) {
        if (!((Object) this instanceof LocalPlayer)) return;
        if (!(target instanceof Player)) return;
        BetterPvPSprintConfig config = BetterPvPSprintClient.getConfig();
        if (config != null && config.isSprintResetOnHit()) {
            BetterPvPSprintClient.triggerWTap();
        }
    }
}
