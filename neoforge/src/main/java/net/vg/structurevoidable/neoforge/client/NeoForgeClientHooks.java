package net.vg.structurevoidable.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.vg.structurevoidable.client.gui.screen.option.ClientOptionScreen;
import net.vg.structurevoidable.StructureVoidableClient;
import net.vg.structurevoidable.Constants;
import net.vg.structurevoidable.util.ModKeyMaps;

// The loader filters this class before linking its client-only signatures.
//? if >=26.1 {
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
//? } else {
/*@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
*///? }
public final class NeoForgeClientHooks {
    private NeoForgeClientHooks() {}

    /** Fires before client setup; keys registered later work but are missing from Controls and can't be rebound. */
    @SubscribeEvent
    public static void keyMappings(RegisterKeyMappingsEvent event) {
        ModKeyMaps.mappings().forEach(event::register);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(StructureVoidableClient::initializeClientWithNativeKeys);
        ModList.get().getModContainerById(Constants.MOD_ID).orElseThrow()
                .registerExtensionPoint(IConfigScreenFactory.class,
                        (container, parent) -> new ClientOptionScreen(parent));
    }
}
