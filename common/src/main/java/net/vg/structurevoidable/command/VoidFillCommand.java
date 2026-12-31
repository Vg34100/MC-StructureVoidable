package net.vg.structurevoidable.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.vg.structurevoidable.Constants;

/**
 * /structurevoidable fillvoids [from to] : air becomes structure voids.
 * /structurevoidable clearvoids [from to] : structure voids become air.
 * Without coordinates the box is the save area of the Save-mode structure block you look at, which
 * vanilla's /fill can't aim at. Same block limit as /fill's default (32768).
 */
public final class VoidFillCommand {
    private static final int LIMIT = 32768;

    private VoidFillCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Constants.MOD_ID)
                //? if >=26.1 {
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                //? } else {
                /*.requires(source -> source.hasPermission(2))
                *///? }
                .then(Commands.literal("fillvoids")
                        .executes(context -> lookedAt(context, true))
                        .then(Commands.argument("from", BlockPosArgument.blockPos())
                                .then(Commands.argument("to", BlockPosArgument.blockPos())
                                        .executes(context -> box(context, true)))))
                .then(Commands.literal("clearvoids")
                        .executes(context -> lookedAt(context, false))
                        .then(Commands.argument("from", BlockPosArgument.blockPos())
                                .then(Commands.argument("to", BlockPosArgument.blockPos())
                                        .executes(context -> box(context, false))))));
    }

    private static int box(CommandContext<CommandSourceStack> context, boolean fill) throws CommandSyntaxException {
        BlockPos from = BlockPosArgument.getLoadedBlockPos(context, "from");
        BlockPos to = BlockPosArgument.getLoadedBlockPos(context, "to");
        return run(context.getSource(), from, to, fill);
    }

    private static int lookedAt(CommandContext<CommandSourceStack> context, boolean fill) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        var player = source.getPlayerOrException();
        HitResult hit = player.pick(20.0, 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK
                || !(source.getLevel().getBlockEntity(block.getBlockPos()) instanceof StructureBlockEntity structure)
                || structure.getMode() != StructureMode.SAVE) {
            source.sendFailure(Component.translatableWithFallback("commands.structurevoidable.voids.no_structure_block",
                    "Look at a structure block in Save mode, or give two corners"));
            return 0;
        }
        var size = structure.getStructureSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) {
            source.sendFailure(Component.translatableWithFallback("commands.structurevoidable.voids.empty_area",
                    "That structure block's save area is empty"));
            return 0;
        }
        BlockPos from = structure.getBlockPos().offset(structure.getStructurePos());
        BlockPos to = from.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        return run(source, from, to, fill);
    }

    private static int run(CommandSourceStack source, BlockPos a, BlockPos b, boolean fill) {
        int minX = Math.min(a.getX(), b.getX()), minY = Math.min(a.getY(), b.getY()), minZ = Math.min(a.getZ(), b.getZ());
        int maxX = Math.max(a.getX(), b.getX()), maxY = Math.max(a.getY(), b.getY()), maxZ = Math.max(a.getZ(), b.getZ());
        long volume = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        if (volume > LIMIT) {
            source.sendFailure(Component.translatableWithFallback("commands.structurevoidable.voids.too_big",
                    "Too many blocks in the specified area (maximum %s, specified %s)", LIMIT, volume));
            return 0;
        }
        ServerLevel level = source.getLevel();
        BlockState voidState = Blocks.STRUCTURE_VOID.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        int changed = 0;
        for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            BlockState state = level.getBlockState(pos);
            if (fill ? state.isAir() : state.is(Blocks.STRUCTURE_VOID)) {
                level.setBlock(pos, fill ? voidState : air, 2); // like /fill: clients update, no neighbour updates
                changed++;
            }
        }
        final int count = changed;
        if (count == 0) {
            source.sendFailure(Component.translatableWithFallback(fill ? "commands.structurevoidable.fillvoids.none" : "commands.structurevoidable.clearvoids.none",
                    fill ? "No air in that area" : "No structure voids in that area"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatableWithFallback(fill ? "commands.structurevoidable.fillvoids.success" : "commands.structurevoidable.clearvoids.success",
                fill ? "Filled %s air blocks with structure voids" : "Turned %s structure voids back into air", count), true);
        return count;
    }
}
