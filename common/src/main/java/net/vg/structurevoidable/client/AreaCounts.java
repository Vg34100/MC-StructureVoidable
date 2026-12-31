package net.vg.structurevoidable.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Voids, air and other blocks in a Save-mode structure block's area, counted from the loaded client
 * world the way the audit counts a saved template: voids are skipped (terrain stays), saved air clears
 * terrain. Recounted at most once a second per structure block.
 */
public final class AreaCounts {
    private static BlockPos lastPos;
    private static long lastTime = Long.MIN_VALUE;
    private static int lastKey;
    private static int[] last;

    private AreaCounts() {}

    /** {voids, air, blocks}, or null if the area is empty. */
    public static int[] get(Level level, StructureBlockEntity structure) {
        var size = structure.getStructureSize();
        if (level == null || size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) return null;
        BlockPos from = structure.getBlockPos().offset(structure.getStructurePos());
        int key = from.hashCode() * 31 + size.hashCode();
        long now = level.getGameTime();
        if (structure.getBlockPos().equals(lastPos) && key == lastKey && now - lastTime < 20 && last != null) return last;
        int voids = 0, air = 0, blocks = 0;
        for (BlockPos pos : BlockPos.betweenClosed(from, from.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.STRUCTURE_VOID)) voids++;
            else if (state.isAir()) air++;
            else blocks++;
        }
        lastPos = structure.getBlockPos().immutable();
        lastKey = key;
        lastTime = now;
        last = new int[]{voids, air, blocks};
        return last;
    }
}
