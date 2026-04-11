package com.Ritesh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;

@Environment(EnvType.CLIENT)
public class BetterPvPSprintConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private boolean enabled = true;
    private boolean waterSprintEnabled = false;
    private boolean sprintResetOnHit = true;
    private int wTapDelay = 5;
    private int minFoodLevel = 6;
    private boolean disableOnElytra = true;
    private boolean sneakToStop = true;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean v) { enabled = v; }
    public boolean isWaterSprintEnabled() { return waterSprintEnabled; }
    public void setWaterSprintEnabled(boolean v) { waterSprintEnabled = v; }
    public boolean isSprintResetOnHit() { return sprintResetOnHit; }
    public void setSprintResetOnHit(boolean v) { sprintResetOnHit = v; }
    public int getWTapDelay() { return wTapDelay; }
    public void setWTapDelay(int v) { wTapDelay = v; }
    public int getMinFoodLevel() { return minFoodLevel; }
    public void setMinFoodLevel(int v) { minFoodLevel = v; }
    public boolean isDisableOnElytra() { return disableOnElytra; }
    public void setDisableOnElytra(boolean v) { disableOnElytra = v; }
    public boolean isSneakToStop() { return sneakToStop; }
    public void setSneakToStop(boolean v) { sneakToStop = v; }

    public void save() {
        Path path = getConfigPath();
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            BetterPvPSprint.LOGGER.warn("Failed to save config", e);
        }
    }

    public static BetterPvPSprintConfig load() {
        Path path = getConfigPath();
        if (Files.exists(path)) {
            try (BufferedReader reader = Files.newBufferedReader(path)) {
                BetterPvPSprintConfig config = GSON.fromJson(reader, BetterPvPSprintConfig.class);
                if (config != null) return config;
            } catch (IOException e) {
                BetterPvPSprint.LOGGER.warn("Failed to load config", e);
            }
        }
        BetterPvPSprintConfig config = new BetterPvPSprintConfig();
        config.save();
        return config;
    }

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("auto-sprint.json");
    }
}