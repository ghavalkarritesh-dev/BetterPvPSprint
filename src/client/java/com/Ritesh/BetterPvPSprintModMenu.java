package com.Ritesh;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class BetterPvPSprintModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            BetterPvPSprintConfig config = BetterPvPSprintClient.getConfig();
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("BetterPvPSprint Config"));
            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
            ConfigEntryBuilder eb = builder.entryBuilder();

            general.addEntry(eb.startBooleanToggle(Text.literal("Auto Sprint"), config.isEnabled())
                    .setDefaultValue(true).setTooltip(Text.literal("Automatically sprint while moving"))
                    .setSaveConsumer(config::setEnabled).build());
            general.addEntry(eb.startBooleanToggle(Text.literal("Water Sprint"), config.isWaterSprintEnabled())
                    .setDefaultValue(false).setTooltip(Text.literal("Allows sprinting in water"))
                    .setSaveConsumer(config::setWaterSprintEnabled).build());
            general.addEntry(eb.startBooleanToggle(Text.literal("Better W-Tap"), config.isSprintResetOnHit())
                    .setDefaultValue(true).setTooltip(Text.literal("Stops movement briefly on hit for better knockback"))
                    .setSaveConsumer(config::setSprintResetOnHit).build());
            general.addEntry(eb.startIntSlider(Text.literal("W-Tap Delay (ticks)"), config.getWTapDelay(), 0, 10)
                    .setDefaultValue(5).setTooltip(Text.literal("Ticks to stop movement after hit"))
                    .setSaveConsumer(config::setWTapDelay).build());
            general.addEntry(eb.startIntSlider(Text.literal("Min Food Level"), config.getMinFoodLevel(), 0, 20)
                    .setDefaultValue(6).setTooltip(Text.literal("Minimum hunger required to sprint"))
                    .setSaveConsumer(config::setMinFoodLevel).build());
            general.addEntry(eb.startBooleanToggle(Text.literal("Disable on Elytra"), config.isDisableOnElytra())
                    .setDefaultValue(true).setTooltip(Text.literal("Stops sprinting while gliding"))
                    .setSaveConsumer(config::setDisableOnElytra).build());
            general.addEntry(eb.startBooleanToggle(Text.literal("Sneak to Stop Sprint"), config.isSneakToStop())
                    .setDefaultValue(true).setTooltip(Text.literal("Sneaking cancels sprint"))
                    .setSaveConsumer(config::setSneakToStop).build());

            builder.setSavingRunnable(config::save);
            return builder.build();
        };
    }
}