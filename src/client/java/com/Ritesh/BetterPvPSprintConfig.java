package com.Ritesh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;

public class BetterPvPSprintConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("betterpvpsprint.json");

    private boolean sprintEnabled = true;
    private boolean waterSprintEnabled = false;
    private boolean sprintResetOnHit = true;

    // NEW (your actual W-tap control)
    private int wTapDelay = 2;

    // keep for safety (can delete later if unused)
    private int sprintResetDelay = 3;

    private int minFoodLevel = 14;
    private boolean disableOnElytra = true;
    private boolean sneakToStop = true;

    public static BetterPvPSprintConfig load() {
        if (CONFIG_PATH.toFile().exists()) {
            try (Reader reader = new FileReader(CONFIG_PATH.toFile())) {
                return GSON.fromJson(reader, BetterPvPSprintConfig.class);
            } catch (Exception e) {
                return new BetterPvPSprintConfig();
            }
        }
        return new BetterPvPSprintConfig();
    }

    public void save() {
        try (Writer writer = new FileWriter(CONFIG_PATH.toFile())) {
            GSON.toJson(this, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== GETTERS / SETTERS =====

    public boolean isEnabled() { return sprintEnabled; }
    public void setEnabled(boolean v) { sprintEnabled = v; }

    public boolean isWaterSprintEnabled() { return waterSprintEnabled; }
    public void setWaterSprintEnabled(boolean v) { waterSprintEnabled = v; }

    public boolean isSprintResetOnHit() { return sprintResetOnHit; }
    public void setSprintResetOnHit(boolean v) { sprintResetOnHit = v; }

    // === W-TAP DELAY (MAIN FEATURE) ===
    public int getWTapDelay() { return wTapDelay; }

    public void setWTapDelay(int v) {
        wTapDelay = Math.max(0, Math.min(10, v));
    }

    // optional legacy (safe to remove later)
    public int getSprintResetDelay() { return sprintResetDelay; }
    public void setSprintResetDelay(int v) { sprintResetDelay = v; }

    public int getMinFoodLevel() { return minFoodLevel; }
    public void setMinFoodLevel(int v) { minFoodLevel = v; }

    public boolean isDisableOnElytra() { return disableOnElytra; }
    public void setDisableOnElytra(boolean v) { disableOnElytra = v; }

    public boolean isSneakToStop() { return sneakToStop; }
    public void setSneakToStop(boolean v) { sneakToStop = v; }
}