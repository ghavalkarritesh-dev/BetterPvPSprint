package com.Ritesh;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class BetterPvPSprintClient implements ClientModInitializer {

    private static final String KEY_TOGGLE = "key.betterpvpsprint.toggle";
    private static final String KEY_WATER_TOGGLE = "key.betterpvpsprint.water_toggle";
    private static final String KEY_WTAP_TOGGLE = "key.betterpvpsprint.wtap_toggle";
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath("betterpvpsprint", "custom_category")
    );

    private KeyMapping toggleKey;
    private KeyMapping waterToggleKey;
    private KeyMapping wTapToggleKey;

    private static BetterPvPSprintConfig config;
    public static BetterPvPSprintConfig getConfig() { return config; }

    private int wTapCooldown = 0;
    private boolean wasClicking = false;

    @Override
    public void onInitializeClient() {
        config = BetterPvPSprintConfig.load();

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                KEY_TOGGLE,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                CATEGORY
        ));

        waterToggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                KEY_WATER_TOGGLE,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY
        ));

        wTapToggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                KEY_WTAP_TOGGLE,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (toggleKey.consumeClick()) {
                config.setEnabled(!config.isEnabled());
                config.save();
                msg(client, "Auto Sprint", config.isEnabled());
            }

            while (waterToggleKey.consumeClick()) {
                config.setWaterSprintEnabled(!config.isWaterSprintEnabled());
                config.save();
                msg(client, "Water Sprint", config.isWaterSprintEnabled());
            }

            while (wTapToggleKey.consumeClick()) {
                config.setSprintResetOnHit(!config.isSprintResetOnHit());
                config.save();
                wTapCooldown = 0;
                msg(client, "Better W-Tap", config.isSprintResetOnHit());
            }

            applyBetterPvPSprint(client);
        });
    }

    private void applyBetterPvPSprint(Minecraft client) {
        if (client.player == null) return;

        // Vehicle check
        if (client.player.isPassenger()) {
            stopSprint(client);
            return;
        }

        // Elytra check
        if (config.isDisableOnElytra() && client.player.isFallFlying()) {
            stopSprint(client);
            return;
        }

        // Sneak to stop
        if (config.isSneakToStop() && client.player.isCrouching()) {
            stopSprint(client);
            return;
        }

        // Water logic
        if (client.player.isInWater()) {
            if (!config.isWaterSprintEnabled() || !client.options.keyUp.isDown()) {
                stopSprint(client);
            } else {
                client.player.setSprinting(true);
            }
            return;
        }

        // Auto sprint disabled
        if (!config.isEnabled()) {
            stopSprint(client);
            return;
        }

        // Movement check
        boolean movingForward = client.options.keyUp.isDown();
        boolean strafing = client.options.keyLeft.isDown() || client.options.keyRight.isDown();
        if (!movingForward && !strafing) {
            stopSprint(client);
            return;
        }

        // Food check
        if (client.player.getFoodData().getFoodLevel() < config.getMinFoodLevel()) {
            stopSprint(client);
            return;
        }

        // W-Tap detection — trigger on new click hitting an entity
        if (config.isSprintResetOnHit()) {
            boolean isClicking = client.options.keyAttack.isDown();
            if (isClicking && !wasClicking
                    && client.hitResult != null
                    && client.hitResult.getType() == HitResult.Type.ENTITY) {
                wTapCooldown = config.getWTapDelay();
            }
            wasClicking = isClicking;
        }

        // W-Tap cooldown
        if (config.isSprintResetOnHit() && wTapCooldown > 0) {
            wTapCooldown--;
            stopSprint(client);
            return;
        }

        client.player.setSprinting(true);
    }

    private void stopSprint(Minecraft client) {
        client.player.setSprinting(false);
    }

    private void msg(Minecraft client, String name, boolean state) {
        client.gui.setOverlayMessage(
                Component.literal(name + ": " + (state ? "ON" : "OFF")),
                false
        );
    }
}