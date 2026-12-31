package net.vg.structurevoidable.config;

import com.mojang.datafixers.util.Pair;
import dev.architectury.platform.Platform;
import java.io.IOException;
import net.vg.structurevoidable.Constants;

import java.util.Arrays;

public class ModConfigs {
    public static SimpleConfig CONFIG;
    private static ModConfigProvider configs;
    public static boolean BARRIER_BEHAVIOR;
    public static boolean OUTLINE_VISIBLE;

    public static boolean FULL_BLOCK_OUTLINE; // Retained for compatibility with old config files
    public static String OUTLINE_SIZE;

    public static boolean FULL_BLOCK_RENDER;
    public static String OUTLINE_COLOR;

    public static boolean DISPLAY_BLOCK;
    public static String BLOCK_TYPE;
    public static String CUSTOM_BLOCK;

    public static boolean HOLDING_SHOWS_OUTLINE;
    public static boolean SAVE_AREA_COLORS;
    public static String OUTLINE_RANGE;

    public static void registerConfigs() {
        Constants.LOGGER.info("Registering mod configurations.");
        // Vanilla can query the mixed-in block's shape before the loader is
        // ready. Keep class loading inert; construct the schema during mod init.
        configs = createProvider();

        // Stable name; releases up to 1.0.4 used <name>-<version>.properties (carried over once).
        CONFIG = SimpleConfig.of(SimpleConfig.stablePath(Platform.getConfigFolder(),
                Constants.MOD_ID + "config")).provider(configs)
                .diagnostic(Constants.LOGGER::warn).request();

        assignConfigs();
    }

    static ModConfigProvider createProvider() {
        ModConfigProvider configs = new ModConfigProvider(Constants.MOD_NAME + " Settings");
        Constants.LOGGER.debug("Creating default configuration values.");
        configs.addKeyValuePair(new Pair<>("config.barrier.behavior", true), Arrays.asList(
                "If the structure void should have the same behavior as the barrier for rendering",
                "Default: True"
        ));
        configs.addKeyValuePair(new Pair<>("config.outline.always.visible", false), Arrays.asList(
                "If the outline version of the structure void should always be visible",
                "Caution: May cause lag",
                "Default: False"
        ));
        configs.addKeyValuePair(new Pair<>("config.full.block.outline", true), Arrays.asList( // Old
                "If the breakable and placeable outline should be a full block",
                "Default: True",
                "Old"
        ));
        configs.addKeyValuePair(new Pair<>("config.outline.size", "small"), Arrays.asList(
                "The size to make the breakable and placeable outline",
                "Options include: none, small, medium, and large",
                "Default: small"
        ));

        configs.addKeyValuePair(new Pair<>("config.full.block.render", false), Arrays.asList(
                "If the visible outline render should be a full block",
                "Default: False"
        ));
        configs.addKeyValuePair(new Pair<>("config.outline.color", "default"), Arrays.asList(
                "The color of the outline render",
                "Options include: default, void, barrier",
                "Default: default"
        ));

        configs.addKeyValuePair(new Pair<>("config.display.block", false), Arrays.asList(
                "If the structure void block should display as a Minecraft block",
                "Default: False"
        ));
        configs.addKeyValuePair(new Pair<>("config.block.type", "stone"), Arrays.asList(
                "The block to display when Display as Block is enabled",
                "Options include: stone, deepslate, dirt, netherrack, endstone, glass, tinted_glass, red_glass and custom",
                "Default: stone"
        ));
        configs.addKeyValuePair(new Pair<>("config.custom.block", "minecraft:stone"), Arrays.asList(
                "The block id drawn when Block Type is custom, e.g. minecraft:oak_planks",
                "An unknown id draws stone and logs a warning",
                "Default: minecraft:stone"
        ));
        configs.addKeyValuePair(new Pair<>("config.holding.shows.outline", true), Arrays.asList(
                "If holding a structure void (either hand, any game mode) should show the outlines",
                "Default: True"
        ));
        configs.addKeyValuePair(new Pair<>("config.save.area.colors", true), Arrays.asList(
                "If voids inside a save-mode structure block's area are green and voids outside it orange",
                "Default: True"
        ));
        configs.addKeyValuePair(new Pair<>("config.outline.range", "short"), Arrays.asList(
                "How far away outlines are drawn",
                "Options include: short (11 blocks), medium (24 blocks), far (48 blocks)",
                "Default: short"
        ));
        return configs;
    }

    static void assignConfigs() {
        Constants.LOGGER.info("Assigning configuration values.");
        // Assign configuration values to fields
        BARRIER_BEHAVIOR = CONFIG.getOrDefault("config.barrier.behavior", true);
        OUTLINE_VISIBLE = CONFIG.getOrDefault("config.outline.always.visible", false);
        FULL_BLOCK_OUTLINE = CONFIG.getOrDefault("config.full.block.outline", true); // Old
        OUTLINE_SIZE = CONFIG.getOrDefault("config.outline.size", "small");

        FULL_BLOCK_RENDER = CONFIG.getOrDefault("config.full.block.render", false);
        OUTLINE_COLOR = CONFIG.getOrDefault("config.outline.color", "default");

        DISPLAY_BLOCK = CONFIG.getOrDefault("config.display.block", false);
        BLOCK_TYPE = CONFIG.getOrDefault("config.block.type", "stone");
        CUSTOM_BLOCK = CONFIG.getOrDefault("config.custom.block", "minecraft:stone");

        HOLDING_SHOWS_OUTLINE = CONFIG.getOrDefault("config.holding.shows.outline", true);
        SAVE_AREA_COLORS = CONFIG.getOrDefault("config.save.area.colors", true);
        OUTLINE_RANGE = CONFIG.getOrDefault("config.outline.range", "short");

        Constants.LOGGER.info("All {} configurations have been set properly.", configs.getConfigsList().size());
    }

    public static void saveConfigs() {
        try {
            new SettingsDraft().save();
        } catch (IOException | IllegalStateException failure) {
            Constants.LOGGER.error("Could not save StructureVoidable settings", failure);
        }
    }
}
