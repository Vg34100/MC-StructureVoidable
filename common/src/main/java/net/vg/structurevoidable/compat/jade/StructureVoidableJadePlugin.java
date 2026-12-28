package net.vg.structurevoidable.compat.jade;

import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.StructureBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Optional Jade look-at tooltips for structure and jigsaw blocks. Never loaded without Jade. */
@WailaPlugin
public final class StructureVoidableJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // Both block entities sync their settings to the client, so no server data is needed.
        registration.registerBlockComponent(StructureTooltips.STRUCTURE_BLOCK, StructureBlock.class);
        registration.registerBlockComponent(StructureTooltips.JIGSAW, JigsawBlock.class);
    }
}
