package net.vg.structurevoidable.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.vg.playtest.Playtest;
import net.vg.structurevoidable.client.StructureAreas;
import net.vg.structurevoidable.client.gui.screen.option.ClientOptionScreen;
import net.vg.structurevoidable.render.VoidVisibility;
import net.vg.structurevoidable.config.ModConfigs;

/** Trailer helpers (test only). */
public final class VoidHooks {
    private VoidHooks() {}

    /** client ...#set VISIBLE(true|false) BLOCKTYPE(none|default|stone|...) [SIZE] : put the display settings in a known state. */
    public static void set(Minecraft mc, String args) { // playtest-allow: setup: a known starting state; the release check then changes it with the real keys
        String[] a = args.trim().split("\\s+");
        ModConfigs.OUTLINE_VISIBLE = Boolean.parseBoolean(a[0]);
        ModConfigs.BLOCK_TYPE = a[1];
        ModConfigs.DISPLAY_BLOCK = !a[1].equals("none") && !a[1].equals("default");
        if (a.length > 2) ModConfigs.OUTLINE_SIZE = a[2];
        Playtest.note("voids visible=" + ModConfigs.OUTLINE_VISIBLE + " block=" + ModConfigs.BLOCK_TYPE + " size=" + ModConfigs.OUTLINE_SIZE);
    }

    /** expect ...#is VISIBLE BLOCKTYPE SIZE ('-' = any) : the display settings now. */
    public static boolean is(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        Playtest.note("voids visible=" + ModConfigs.OUTLINE_VISIBLE + " block=" + ModConfigs.BLOCK_TYPE + " size=" + ModConfigs.OUTLINE_SIZE);
        return (a[0].equals("-") || Boolean.parseBoolean(a[0]) == ModConfigs.OUTLINE_VISIBLE)
                && (a[1].equals("-") || a[1].equals(ModConfigs.BLOCK_TYPE))
                && (a.length < 3 || a[2].equals("-") || a[2].equals(String.valueOf(ModConfigs.OUTLINE_SIZE)));
    }

    /** expect ...#area X Y Z inside|outside|none : how the void at X Y Z is classed against nearby save areas. */
    public static boolean area(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        String now = !StructureAreas.any() ? "none" : StructureAreas.inside(pos) ? "inside" : "outside";
        Playtest.note("void " + pos.toShortString() + " is " + now + ", colour " + Integer.toHexString(VoidVisibility.color(pos)));
        return now.equals(a[3]);
    }

    /** expect ...#shown X Y Z true|false : would the void at X Y Z be drawn now. */
    public static boolean shown(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        boolean now = VoidVisibility.shouldShow(pos);
        Playtest.note("void " + pos.toShortString() + " shown=" + now);
        return now == Boolean.parseBoolean(a[3]);
    }

    /** client ...#range short|medium|far : outline range for a screenshot. */
    public static void range(Minecraft mc, String args) { // playtest-allow: setup: outline range for the far screenshot
        ModConfigs.OUTLINE_RANGE = args.trim();
        Playtest.note("outline range " + ModConfigs.OUTLINE_RANGE);
    }

    /** client ...#settings : open the mod's settings screen (normally reached through Mod Menu). */
    public static void settings(Minecraft mc, String args) { // playtest-allow: setup: the settings screen for a screenshot
        Playtest.setScreen(mc, new ClientOptionScreen(null));
    }

    /** client ...#full true|false : full-block outlines, so colours read well in a screenshot. */
    public static void full(Minecraft mc, String args) { // playtest-allow: setup: outline style for a screenshot
        ModConfigs.FULL_BLOCK_RENDER = Boolean.parseBoolean(args.trim());
    }

    /** client ...#custom BLOCK_ID : the Custom Block setting. */
    public static void custom(Minecraft mc, String args) { // playtest-allow: setup: the custom block id for a screenshot
        ModConfigs.CUSTOM_BLOCK = args.trim();
    }

    private static java.util.concurrent.CompletableFuture<?> reload;

    /** client ...#lang CODE : select a game language and reload resources, like the language screen does. */
    public static void lang(Minecraft mc, String args) { // playtest-allow: setup: pick the game language for translation screenshots
        String code = args.trim();
        mc.options.languageCode = code;
        mc.getLanguageManager().setSelected(code);
        reload = mc.reloadResourcePacks();
        Playtest.note("language -> " + code);
    }

    /** waitfor ...#langReady CODE : true once CODE is selected and the resource reload finished. */
    public static boolean langReady(Minecraft mc, String args) {
        return reload != null && reload.isDone() && args.trim().equals(mc.getLanguageManager().getSelected());
    }

    /** expect ...#block X Y Z ID : the block at X Y Z in the client world. */
    public static boolean block(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()).toString();
        Playtest.note("block " + pos.toShortString() + " = " + id);
        return id.equals(a[3]);
    }
}
