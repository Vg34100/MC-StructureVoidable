package net.vg.structurevoidable.forge.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.vg.structurevoidable.client.gui.screen.option.ClientOptionScreen;
import net.vg.structurevoidable.StructureVoidableClient;
import net.vg.structurevoidable.Constants;
import net.vg.structurevoidable.util.ModKeyMaps;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeClientHooks {
    private ForgeClientHooks() {}

    /** Forge fires this before client setup; registering later loses saved key bindings. */
    @SubscribeEvent
    public static void keyMappings(RegisterKeyMappingsEvent event) {
        ModKeyMaps.mappings().forEach(event::register);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(StructureVoidableClient::initializeClientWithNativeKeys);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ClientOptionScreen(parent)));
    }
}
