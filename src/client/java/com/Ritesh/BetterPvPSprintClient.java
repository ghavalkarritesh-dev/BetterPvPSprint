package com.Ritesh;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BetterPvPSprintClient implements ClientModInitializer {

    private static final String KEY_TOGGLE = "key.auto_sprint.toggle";
    private static final String KEY_WATER_TOGGLE = "key.auto_sprint.water_toggle";
    private static final int MIN_FOOD_LEVEL_TO_SPRINT = 7;

    private static final KeyBinding.Category SPRINT_CATEGORY =
            KeyBinding.Category.create(Identifier.of("betterpvpsprint", "general"));

    private KeyBinding toggleKey;
    private KeyBinding waterToggleKey;
    private BetterPvPSprintConfig config;

    @Override
    public void onInitializeClient() {
        config = BetterPvPSprintConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                KEY_TOGGLE,
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                SPRINT_CATEGORY
        ));

        waterToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                KEY_WATER_TOGGLE,
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                SPRINT_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                config.setEnabled(!config.isEnabled());
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal("Auto Sprint: " + (config.isEnabled() ? "ON" : "OFF")),
                        true
                    );
                }
            }

            while (waterToggleKey.wasPressed()) {
                config.setWaterSprintEnabled(!config.isWaterSprintEnabled());
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal("Water Sprint: " + (config.isWaterSprintEnabled() ? "ON" : "OFF")),
                        true
                    );
                }
            }

            applyBetterPvPSprint(client);
        });
    }

    private void applyBetterPvPSprint(MinecraftClient client) {
        if (client.player == null) return;

        if (client.player.hasVehicle()) {
            client.player.setSprinting(false);
            client.options.sprintKey.setPressed(false);
            return;
        }

        boolean inWater = client.player.isTouchingWater();

        if (inWater) {
            boolean movingInWater = client.player.forwardSpeed != 0 || client.player.sidewaysSpeed != 0;
            if (!config.isWaterSprintEnabled() || !movingInWater) {
                client.player.setSprinting(false);
                client.options.sprintKey.setPressed(false);
            } else {
                client.player.setSprinting(true);
            }
            return;
        }

        if (!config.isEnabled()) {
            client.player.setSprinting(false);
            client.options.sprintKey.setPressed(false);
            return;
        }

        boolean isMoving = client.player.forwardSpeed != 0 || client.player.sidewaysSpeed != 0;

        if (!isMoving) {
            client.player.setSprinting(false);
            return;
        }

        if (client.player.getHungerManager().getFoodLevel() < MIN_FOOD_LEVEL_TO_SPRINT) {
            client.player.setSprinting(false);
            return;
        }

        client.player.setSprinting(true);
    }
}