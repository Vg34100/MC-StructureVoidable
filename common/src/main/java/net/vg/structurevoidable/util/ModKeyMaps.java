package net.vg.structurevoidable.util;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.vg.structurevoidable.Constants;
import net.vg.structurevoidable.config.ModConfigs;

import java.util.Arrays;
import java.util.List;

public class ModKeyMaps {
    //? if >=26.3 {
    /*private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYBOARD;
    *///? } else {
    private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYSYM;
    //? }
    //? if >=26.1 {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.MISC;
    //? } else {
    /*private static final String CATEGORY = KeyMapping.CATEGORY_MISC;
    *///? }

    public static final KeyMapping CUSTOM_KEYMAPPING = new KeyMapping(
            "key.toggle_outline_visible",
            KEY_TYPE,
            InputConstants.KEY_INSERT,
            CATEGORY
    );

    public static final KeyMapping CYCLE_OUTLINE_SIZE_KEYMAPPING = new KeyMapping(
            "key.cycle_outline_size",
            KEY_TYPE,
            InputConstants.KEY_I,
            CATEGORY
    );

    public static final KeyMapping CYCLE_BLOCK_TYPE_KEYMAPPING = new KeyMapping(
            "key.cycle_block_type",
            KEY_TYPE,
            // 26.2 added a vanilla Friends key on O; a shared key only fires one of them
            //? if >=26.2 {
            /*InputConstants.KEY_K,
            *///? } else {
            InputConstants.KEY_O,
            //? }
            CATEGORY
    );

    private static final List<String> OUTLINE_SIZES = Arrays.asList("none", "small", "medium", "large");
    private static final List<String> BLOCK_TYPES = new java.util.ArrayList<>(Arrays.asList("none", "default"));
    static { BLOCK_TYPES.addAll(net.vg.structurevoidable.render.DisplayBlocks.TYPES); }

    /** All key mappings, for loaders that register them through a native event. */
    public static List<KeyMapping> mappings() {
        return List.of(CUSTOM_KEYMAPPING, CYCLE_OUTLINE_SIZE_KEYMAPPING, CYCLE_BLOCK_TYPE_KEYMAPPING);
    }

    /** Fabric/NeoForge: Architectury registration plus key handlers. */
    public static void register() {
        mappings().forEach(KeyMappingRegistry::register);
        registerHandlers();
    }

    /**
     * Key handlers only. Forge 1.20.1 fires RegisterKeyMappingsEvent before client setup, so
     * its keys are registered natively (ForgeClientHooks) and setup only calls this.
     */
    public static void registerHandlers() {
        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            while (CUSTOM_KEYMAPPING.consumeClick()) {
                // Do action here
                ModConfigs.OUTLINE_VISIBLE = !ModConfigs.OUTLINE_VISIBLE;
                ModConfigs.saveConfigs();
            }

            // Handle cycling outline size
            while (CYCLE_OUTLINE_SIZE_KEYMAPPING.consumeClick()) {
                cycleOutlineSize();
                ModConfigs.saveConfigs();
            }

            while (CYCLE_BLOCK_TYPE_KEYMAPPING.consumeClick()) {
                cycleBlockType();
                ModConfigs.saveConfigs();
            }

        });
    }

    private static void cycleOutlineSize() {
        // Get the current index of OUTLINE_SIZE
        int currentIndex = OUTLINE_SIZES.indexOf(ModConfigs.OUTLINE_SIZE);

        // Move to the next index, wrapping around if necessary
        int nextIndex = (currentIndex + 1) % OUTLINE_SIZES.size();
        ModConfigs.OUTLINE_SIZE = OUTLINE_SIZES.get(nextIndex);

        // Log the change (or notify the player in-game if desired)
        Constants.LOGGER.info("Outline size set to: {}", ModConfigs.OUTLINE_SIZE);
    }

    private static void cycleBlockType() {
        // Get the current index of BLOCK_TYPE
        int currentIndex = BLOCK_TYPES.indexOf(ModConfigs.BLOCK_TYPE);

        // Move to the next index, wrapping around if necessary
        int nextIndex = (currentIndex + 1) % BLOCK_TYPES.size();

        switch (nextIndex) {
            case 0: // 'none'
                ModConfigs.OUTLINE_VISIBLE = false; // Turn on outline visibility
                ModConfigs.DISPLAY_BLOCK = false; // Turn on display block
                ModConfigs.BLOCK_TYPE = "none"; // Set block type to none
                break;
            case 1: // 'default'
                ModConfigs.OUTLINE_VISIBLE = true; // Turn on outline visibility
                ModConfigs.DISPLAY_BLOCK = false; // Turn off display block
                ModConfigs.BLOCK_TYPE = "default"; // Set block type to default
                break;
            default: // All other block types
                ModConfigs.OUTLINE_VISIBLE = true; // Keep outline visibility on
                ModConfigs.DISPLAY_BLOCK = true; // Keep display block on
                ModConfigs.BLOCK_TYPE = BLOCK_TYPES.get(nextIndex); // Set to the current block type
                break;
        }

        // Log the change (or notify the player in-game if desired)
        Constants.LOGGER.info("Block display set to: {} (Display block: {}, Outline visible: {})", ModConfigs.BLOCK_TYPE, ModConfigs.DISPLAY_BLOCK, ModConfigs.OUTLINE_VISIBLE);
    }


}
