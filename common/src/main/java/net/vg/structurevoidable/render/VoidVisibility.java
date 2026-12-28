package net.vg.structurevoidable.render;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.vg.structurevoidable.client.StructureAreas;
import net.vg.structurevoidable.config.ModConfigs;

/** When and how a structure void outline is drawn; shared by every renderer generation. */
public final class VoidVisibility {
    public static final int INSIDE_SAVE_AREA = 0xFF55FF70;
    public static final int OUTSIDE_SAVE_AREA = 0xFFFF8C1A;

    private VoidVisibility() {}

    /** Either hand holds a structure void. Game mode doesn't matter. */
    public static boolean holdingVoid(Player player) {
        return player != null && (player.getMainHandItem().is(Items.STRUCTURE_VOID)
                || player.getOffhandItem().is(Items.STRUCTURE_VOID));
    }

    /** Should the void at this position be drawn right now. */
    public static boolean shouldShow(BlockPos pos) {
        if (ModConfigs.OUTLINE_VISIBLE) return true;
        if (ModConfigs.HOLDING_SHOWS_OUTLINE && holdingVoid(Minecraft.getInstance().player)) return true;
        // A structure block with "Show invisible blocks" on shows the voids it will skip.
        return StructureAreas.showAirAt(pos);
    }

    public static double rangeSq() {
        double range = switch (String.valueOf(ModConfigs.OUTLINE_RANGE)) {
            case "medium" -> 24.0;
            case "far" -> 48.0;
            default -> Math.sqrt(128.0); // the original fixed range
        };
        return range * range;
    }

    /** Outline colour, ARGB. Save-area colours win over the chosen colour near a save-mode structure block. */
    public static int color(BlockPos pos) {
        if (ModConfigs.SAVE_AREA_COLORS && StructureAreas.any()) {
            return StructureAreas.inside(pos) ? INSIDE_SAVE_AREA : OUTSIDE_SAVE_AREA;
        }
        return switch (String.valueOf(ModConfigs.OUTLINE_COLOR)) {
            case "void" -> pack(0.14F, 0.70F, 0.78F);
            case "barrier" -> pack(1.0F, 0.0F, 0.0F);
            default -> pack(1.0F, 0.75F, 0.75F);
        };
    }

    /**
     * Half-size gap of the small outline. Inside a save area it's drawn a bit bigger than
     * vanilla's own invisible-block marker so the two don't overlap.
     */
    public static double inset(BlockPos pos) {
        if (ModConfigs.FULL_BLOCK_RENDER) return 0.0;
        return ModConfigs.SAVE_AREA_COLORS && StructureAreas.inside(pos) ? 0.40 : 0.45;
    }

    private static int pack(float r, float g, float b) {
        return (0xFF << 24) | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
