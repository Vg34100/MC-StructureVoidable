package net.vg.structurevoidable.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.vg.structurevoidable.Constants;
import net.vg.structurevoidable.mixin.StructureTemplateAccessor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

/**
 * /structurevoidable audit [namespace]
 * Loads every structure template and reports how each one treats the space around its blocks.
 * Saving skips structure voids, so a position missing from a template keeps the terrain;
 * a saved air block clears it. A template with air and no missing positions clears its whole box.
 */
public final class AuditCommand {
    private static final int SHOWN = 8;
    private static final String REPORT = "structurevoidable-audit.txt";

    record Result(String id, Vec3i size, int volume, int saved, int air, int voids, int jigsaws) {
        boolean clearsWholeBox() { return voids == 0 && air > 0; }
    }

    private AuditCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Constants.MOD_ID)
                //? if >=26.1 {
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                //? } else {
                /*.requires(source -> source.hasPermission(2))
                *///? }
                .then(Commands.literal("audit")
                        .executes(context -> audit(context, null))
                        .then(Commands.argument("namespace", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        namespaces(templates(context.getSource())), builder))
                                .executes(context -> audit(context, StringArgumentType.getString(context, "namespace"))))));
    }

    private static StructureTemplateManager templates(CommandSourceStack source) {
        //? if >=26.3 {
        /*return source.getServer().getStructureTemplateManager();
        *///? } else {
        return source.getServer().getStructureManager();
        //? }
    }

    private static TreeSet<String> namespaces(StructureTemplateManager manager) {
        TreeSet<String> names = new TreeSet<>();
        manager.listTemplates().forEach(id -> names.add(id.getNamespace()));
        return names;
    }

    private static int audit(CommandContext<CommandSourceStack> context, String namespace) {
        CommandSourceStack source = context.getSource();
        StructureTemplateManager manager = templates(source);
        List<Result> results = new ArrayList<>();
        int failed = 0;
        for (var id : manager.listTemplates().toList()) {
            if (namespace != null && !id.getNamespace().equals(namespace)) continue;
            try {
                var template = manager.get(id);
                if (template.isPresent()) results.add(inspect(id.toString(), template.get()));
                else failed++;
            } catch (RuntimeException failure) {
                failed++;
                Constants.LOGGER.warn("Audit could not load structure {}", id, failure);
            }
        }
        results.sort(Comparator.comparing(Result::id));
        List<Result> clearing = results.stream().filter(Result::clearsWholeBox)
                .sorted(Comparator.comparingInt(Result::air).reversed()).toList();
        final int checked = results.size(), unreadable = failed;
        String scope = namespace == null ? "" : " in " + namespace;

        source.sendSuccess(() -> Component.literal("Checked " + checked + " structure templates" + scope
                + (unreadable > 0 ? " (" + unreadable + " failed to load)" : "") + "."), false);
        if (checked == 0) return 0;
        source.sendSuccess(() -> Component.literal(clearing.size() + " have air but no structure voids: they clear terrain in their whole box.")
                .withStyle(clearing.isEmpty() ? ChatFormatting.GREEN : ChatFormatting.GOLD), false);
        for (Result result : clearing.subList(0, Math.min(SHOWN, clearing.size()))) {
            source.sendSuccess(() -> Component.literal(" " + result.id()).withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal("  " + size(result.size()) + ", " + result.air() + " air, 0 voids")
                            .withStyle(ChatFormatting.GRAY)), false);
        }
        if (clearing.size() > SHOWN) {
            source.sendSuccess(() -> Component.literal(" ... and " + (clearing.size() - SHOWN) + " more")
                    .withStyle(ChatFormatting.GRAY), false);
        }
        Path report = Path.of(REPORT).toAbsolutePath();
        try {
            Files.write(report, lines(results, scope), StandardCharsets.UTF_8);
            source.sendSuccess(() -> Component.literal("Full list: " + report).withStyle(ChatFormatting.GRAY), false);
        } catch (IOException failure) {
            Constants.LOGGER.warn("Could not write {}", report, failure);
            source.sendFailure(Component.literal("Could not write " + report));
        }
        return checked;
    }

    static Result inspect(String id, StructureTemplate template) {
        Vec3i size = template.getSize();
        int volume = size.getX() * size.getY() * size.getZ();
        var palettes = ((StructureTemplateAccessor) template).structurevoidable$palettes();
        if (palettes.isEmpty()) return new Result(id, size, volume, 0, 0, volume, 0);
        var blocks = palettes.get(0).blocks();
        int air = 0, jigsaws = 0;
        for (var info : blocks) {
            if (info.state().isAir()) air++;
            else if (info.state().is(Blocks.JIGSAW)) jigsaws++;
        }
        return new Result(id, size, volume, blocks.size(), air, Math.max(0, volume - blocks.size()), jigsaws);
    }

    private static List<String> lines(List<Result> results, String scope) {
        List<String> lines = new ArrayList<>();
        lines.add("# Structure Voidable audit" + scope);
        lines.add("# voids = positions not saved in the template (structure voids): terrain stays there.");
        lines.add("# air = saved air blocks: terrain there is cleared when the structure is placed.");
        lines.add("# CLEARS BOX = air and no voids: the whole bounding box replaces the terrain.");
        lines.add("id\tsize\tblocks\tair\tvoids\tjigsaws\tnote");
        for (Result r : results) {
            lines.add(r.id() + "\t" + size(r.size()) + "\t" + (r.saved() - r.air()) + "\t" + r.air() + "\t" + r.voids()
                    + "\t" + r.jigsaws() + "\t" + (r.clearsWholeBox() ? "CLEARS BOX" : ""));
        }
        return lines;
    }

    private static String size(Vec3i size) {
        return size.getX() + "x" + size.getY() + "x" + size.getZ();
    }
}
