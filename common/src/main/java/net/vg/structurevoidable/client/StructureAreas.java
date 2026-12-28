package net.vg.structurevoidable.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;

import java.util.ArrayList;
import java.util.List;

/**
 * The save areas of nearby structure blocks in SAVE mode, refreshed twice a second from the
 * block entities the client already has (vanilla syncs their settings for its own box renderer).
 */
public final class StructureAreas {
    private static final int CHUNK_RADIUS = 8;
    private static final int REFRESH_TICKS = 10;

    /** Inclusive block box of one save area. */
    public record Area(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean showAir) {
        boolean contains(BlockPos pos) {
            return pos.getX() >= minX && pos.getX() <= maxX
                    && pos.getY() >= minY && pos.getY() <= maxY
                    && pos.getZ() >= minZ && pos.getZ() <= maxZ;
        }
    }

    private static volatile List<Area> areas = List.of();
    private static int ticks;

    private StructureAreas() {}

    public static void tick(Minecraft minecraft) {
        if (++ticks < REFRESH_TICKS) return;
        ticks = 0;
        Level level = minecraft.level;
        if (level == null || minecraft.player == null) {
            areas = List.of();
            return;
        }
        List<Area> found = new ArrayList<>();
        int centerX = minecraft.player.blockPosition().getX() >> 4;
        int centerZ = minecraft.player.blockPosition().getZ() >> 4;
        for (int cx = centerX - CHUNK_RADIUS; cx <= centerX + CHUNK_RADIUS; cx++) {
            for (int cz = centerZ - CHUNK_RADIUS; cz <= centerZ + CHUNK_RADIUS; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                for (BlockEntity blockEntity : level.getChunk(cx, cz).getBlockEntities().values()) {
                    if (blockEntity instanceof StructureBlockEntity structure) {
                        Area area = saveArea(structure);
                        if (area != null) found.add(area);
                    }
                }
            }
        }
        areas = List.copyOf(found);
    }

    private static Area saveArea(StructureBlockEntity structure) {
        if (structure.getMode() != StructureMode.SAVE) return null;
        Vec3i size = structure.getStructureSize();
        if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1) return null;
        BlockPos start = structure.getBlockPos().offset(structure.getStructurePos());
        return new Area(start.getX(), start.getY(), start.getZ(),
                start.getX() + size.getX() - 1, start.getY() + size.getY() - 1, start.getZ() + size.getZ() - 1,
                structure.getShowAir());
    }

    /** True when at least one save-mode structure block is near the player. */
    public static boolean any() {
        return !areas.isEmpty();
    }

    /** True when the position will be part of a nearby structure block's saved structure. */
    public static boolean inside(BlockPos pos) {
        for (Area area : areas) if (area.contains(pos)) return true;
        return false;
    }

    /** True when a structure block whose "Show invisible blocks" toggle is on covers the position. */
    public static boolean showAirAt(BlockPos pos) {
        for (Area area : areas) if (area.showAir() && area.contains(pos)) return true;
        return false;
    }
}
