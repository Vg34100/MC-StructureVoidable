package net.vg.structurevoidable.render;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.structurevoidable.Constants;
import net.vg.structurevoidable.config.ModConfigs;

/** The block a structure void is drawn as when "Display as Block" is on; shared by every renderer. */
public final class DisplayBlocks {
    private DisplayBlocks() {}

    /** Choices in the order the settings screen and the cycle key offer them. */
    public static final java.util.List<String> TYPES = java.util.List.of(
            "stone", "deepslate", "dirt", "netherrack", "endstone", "glass", "tinted_glass", "red_glass", "custom");

    private static String warnedId;
    private static String cachedId;
    private static BlockState cachedState;

    public static BlockState state(String type) {
        return switch (String.valueOf(type)) {
            case "deepslate" -> Blocks.DEEPSLATE.defaultBlockState();
            case "dirt" -> Blocks.DIRT.defaultBlockState();
            case "netherrack" -> Blocks.NETHERRACK.defaultBlockState();
            case "endstone" -> Blocks.END_STONE.defaultBlockState();
            case "glass" -> Blocks.GLASS.defaultBlockState();
            case "tinted_glass" -> Blocks.TINTED_GLASS.defaultBlockState();
            // the barrier's red, as a real block that renders in the world (looked up by id: 26.2+ moved dyed blocks into a collection)
            case "red_glass" -> custom("minecraft:red_stained_glass");
            case "custom" -> custom(ModConfigs.CUSTOM_BLOCK);
            default -> Blocks.STONE.defaultBlockState();
        };
    }

    /** The custom block id from the config; a missing or invalid id falls back to stone with one log warning. */
    static BlockState custom(String id) {
        if (id != null && id.equals(cachedId)) return cachedState; // called for every void drawn each frame
        BlockState state = lookup(id);
        cachedId = id;
        cachedState = state;
        return state;
    }

    private static BlockState lookup(String id) {
        //? if >=26.1 {
        var key = id == null ? null : net.minecraft.resources.Identifier.tryParse(id.trim());
        //? } else {
        /*var key = id == null ? null : net.minecraft.resources.ResourceLocation.tryParse(id.trim());
        *///? }
        Block block = key == null ? null : BuiltInRegistries.BLOCK.getOptional(key).orElse(null);
        if (block == null || block == Blocks.AIR || block == Blocks.STRUCTURE_VOID) {
            if (!String.valueOf(id).equals(warnedId)) {
                warnedId = String.valueOf(id);
                Constants.LOGGER.warn("Custom display block '{}' is not a block; drawing stone", id);
            }
            return Blocks.STONE.defaultBlockState();
        }
        return block.defaultBlockState();
    }
}
