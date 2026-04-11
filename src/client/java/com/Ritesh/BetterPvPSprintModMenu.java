package com.Ritesh;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class BetterPvPSprintModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            BetterPvPSprintConfig config = BetterPvPSprintConfig.load();

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.literal("BetterPvPSprint Config"));

            ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
            ConfigEntryBuilder eb = builder.entryBuilder();

            general.addEntry(eb.startBooleanToggle(Component.literal("Auto Sprint"), config.isEnabled())
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Automatically sprint while moving forward"))
                    .setSaveConsumer(config::setEnabled)
                    .build());

            general.addEntry(eb.startBooleanToggle(Component.literal("Water Sprint"), config.isWaterSprintEnabled())
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Allows sprinting in water"))
                    .setSaveConsumer(config::setWaterSprintEnabled)
                    .build());

            general.addEntry(eb.startBooleanToggle(Component.literal("Better W-Tap"), config.isSprintResetOnHit())
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Resets sprint on hit for better knockback"))
                    .setSaveConsumer(config::setSprintResetOnHit)
                    .build());

            general.addEntry(eb.startIntSlider(Component.literal("W-Tap Delay (ticks)"), config.getWTapDelay(), 0, 10)
                    .setDefaultValue(2)
                    .setTooltip(Component.literal("Delay before sprint resumes"))
                    .setSaveConsumer(config::setWTapDelay)
                    .build());

            general.addEntry(eb.startIntSlider(Component.literal("Min Food Level"), config.getMinFoodLevel(), 0, 20)
                    .setDefaultValue(14)
                    .setTooltip(Component.literal("Minimum hunger required to sprint"))
                    .setSaveConsumer(config::setMinFoodLevel)
                    .build());

            general.addEntry(eb.startBooleanToggle(Component.literal("Disable on Elytra"), config.isDisableOnElytra())
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Stops sprinting while gliding"))
                    .setSaveConsumer(config::setDisableOnElytra)
                    .build());

            general.addEntry(eb.startBooleanToggle(Component.literal("Sneak to Stop Sprint"), config.isSneakToStop())
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Sneaking cancels sprint"))
                    .setSaveConsumer(config::setSneakToStop)
                    .build());

            builder.setSavingRunnable(config::save);

            return builder.build();
        };
    }
}