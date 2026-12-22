package net.vg.structurevoidable.playtest;

import net.minecraft.client.Minecraft;
import net.vg.playtest.Playtest;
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
}
