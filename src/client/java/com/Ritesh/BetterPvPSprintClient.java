package com.Ritesh;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class BetterPvPSprintClient implements ClientModInitializer {
    private static final KeyBinding.Category SPRINT_CATEGORY =
            KeyBinding.Category.create(Identifier.of("betterpvpsprint", "general"));

    private KeyBinding toggleKey;
    private KeyBinding waterToggleKey;
    private KeyBinding wTapToggleKey;
    private static BetterPvPSprintConfig config;
    private static BetterPvPSprintClient instance;
    private int wTapCooldown = 0;

    public static BetterPvPSprintConfig getConfig() { return config; }

    public static void triggerWTap() {
        if (instance != null) {
            instance.wTapCooldown = config.getWTapDelay();
        }
    }

    @Override
    public void onInitializeClient() {
        instance = this;
        config = BetterPvPSprintConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auto_sprint.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, SPRINT_CATEGORY));
        waterToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auto_sprint.water_toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, SPRINT_CATEGORY));
        wTapToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auto_sprint.wtap_toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, SPRINT_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                config.setEnabled(!config.isEnabled());
                config.save();
                if (client.player != null)
                    client.player.sendMessage(Text.literal("Auto Sprint: " + (config.isEnabled() ? "ON" : "OFF")), true);
            }
            while (waterToggleKey.wasPressed()) {
                config.setWaterSprintEnabled(!config.isWaterSprintEnabled());
                config.save();
                if (client.player != null)
                    client.player.sendMessage(Text.literal("Water Sprint: " + (config.isWaterSprintEnabled() ? "ON" : "OFF")), true);
            }
            while (wTapToggleKey.wasPressed()) {
                config.setSprintResetOnHit(!config.isSprintResetOnHit());
                config.save();
                wTapCooldown = 0;
                if (client.player != null)
                    client.player.sendMessage(Text.literal("Better W-Tap: " + (config.isSprintResetOnHit() ? "ON" : "OFF")), true);
            }
            applyBetterPvPSprint(client);
        });
    }

    private void applyBetterPvPSprint(MinecraftClient client) {
        if (client.player == null) return;
        if (client.player.hasVehicle()) { client.player.setSprinting(false); return; }
        if (config.isDisableOnElytra() && client.player.isGliding()) { client.player.setSprinting(false); return; }
        if (config.isSneakToStop() && client.player.isSneaking()) { client.player.setSprinting(false); return; }
        if (client.player.isUsingItem()) { client.player.setSprinting(false); return; }
        if (client.player.isTouchingWater()) {
            boolean moving = client.player.forwardSpeed != 0 || client.player.sidewaysSpeed != 0;
            client.player.setSprinting(config.isWaterSprintEnabled() && moving);
            return;
        }
        if (!config.isEnabled()) { client.player.setSprinting(false); return; }
        if (client.player.getHungerManager().getFoodLevel() < config.getMinFoodLevel()) { client.player.setSprinting(false); return; }
        boolean moving = client.player.forwardSpeed != 0 || client.player.sidewaysSpeed != 0;
        if (!moving) { client.player.setSprinting(false); return; }
        if (config.isSprintResetOnHit() && wTapCooldown > 0) { wTapCooldown--; client.player.setSprinting(false); return; }
        client.player.setSprinting(true);
    }
}