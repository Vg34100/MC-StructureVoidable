package net.vg.structurevoidable.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Structure block: name, mode, size, offset. Jigsaw: name, target, pool, final state. */
public enum StructureTooltips implements IBlockComponentProvider {
    STRUCTURE_BLOCK("structure_block"),
    JIGSAW("jigsaw");

    private final String path;

    StructureTooltips(String path) {
        this.path = path;
    }

    //? if >=26.1 {
    @Override
    public net.minecraft.resources.Identifier getUid() {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath("structurevoidable", path);
    }
    //? } else if >=1.21 {
    /*@Override
    public net.minecraft.resources.ResourceLocation getUid() {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("structurevoidable", path);
    }
    *///? } else {
    /*@Override
    public net.minecraft.resources.ResourceLocation getUid() {
        return new net.minecraft.resources.ResourceLocation("structurevoidable", path);
    }
    *///? }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof StructureBlockEntity structure) {
            structure(tooltip, structure, accessor.getLevel());
        } else if (accessor.getBlockEntity() instanceof JigsawBlockEntity jigsaw) {
            jigsaw(tooltip, jigsaw);
        }
    }

    private static void structure(ITooltip tooltip, StructureBlockEntity structure, net.minecraft.world.level.Level level) {
        Component name = structure.hasStructureName()
                ? Component.literal(structure.getStructureName())
                : Component.translatable("jade.structurevoidable.unnamed");
        tooltip.add(line("structure_name", name));
        StructureMode mode = structure.getMode();
        tooltip.add(line("structure_mode", Component.translatable("structure_block.mode." + mode.getSerializedName())));
        if (mode == StructureMode.SAVE || mode == StructureMode.LOAD) {
            Vec3i size = structure.getStructureSize();
            BlockPos offset = structure.getStructurePos();
            tooltip.add(line("structure_size", Component.literal(size.getX() + " x " + size.getY() + " x " + size.getZ())));
            tooltip.add(line("structure_offset", Component.literal(offset.getX() + ", " + offset.getY() + ", " + offset.getZ())));
        }
        if (mode == StructureMode.SAVE) {
            int[] counts = net.vg.structurevoidable.client.AreaCounts.get(level, structure);
            if (counts != null) {
                tooltip.add(Component.translatable("jade.structurevoidable.structure_counts", counts[0], counts[1], counts[2])
                        .withStyle(ChatFormatting.GRAY));
                if (counts[0] == 0 && counts[1] > 0)
                    tooltip.add(Component.translatable("jade.structurevoidable.clears_box").withStyle(ChatFormatting.GOLD));
            }
        }
    }

    private static void jigsaw(ITooltip tooltip, JigsawBlockEntity jigsaw) {
        tooltip.add(line("jigsaw_name", Component.literal(jigsaw.getName().toString())));
        tooltip.add(line("jigsaw_target", Component.literal(jigsaw.getTarget().toString())));
        //? if >=26.1 {
        String pool = jigsaw.getPool().identifier().toString();
        //? } else {
        /*String pool = jigsaw.getPool().location().toString();
        *///? }
        tooltip.add(line("jigsaw_pool", Component.literal(pool)));
        tooltip.add(line("jigsaw_final_state", Component.literal(jigsaw.getFinalState())));
    }

    private static Component line(String key, Component value) {
        return Component.translatable("jade.structurevoidable." + key, value.copy().withStyle(ChatFormatting.GRAY));
    }
}
