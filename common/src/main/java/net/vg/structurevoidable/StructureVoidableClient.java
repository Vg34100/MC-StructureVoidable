package net.vg.structurevoidable;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.vg.structurevoidable.client.StructureAreas;
import net.vg.structurevoidable.block.entity.ModBlockEntities;
import net.vg.structurevoidable.render.StructureVoidBlockEntityRenderer;
import net.vg.structurevoidable.util.ModKeyMaps;

public class StructureVoidableClient {

    /**
     * This method is called to initialize client-specific components.
     * It sets up client-side logic, such as rendering.
     */
    public static void initializeClient() {
        ModKeyMaps.register();
        initializeRenderers();
    }

    /** Forge: keys are registered in the native key-mapping event; this adds handlers and renderers. */
    public static void initializeClientWithNativeKeys() {
        ModKeyMaps.registerHandlers();
        initializeRenderers();
    }

    private static void initializeRenderers() {
        // Log the initialization start
        Constants.LOGGER.info("Initializing client-side components for Structure Voidable...");

        // Register the block entity renderer for the Structure Void Block Entity
        Constants.LOGGER.info("Registering Structure Void Block Entity Renderer...");
        BlockEntityRendererRegistry.register(
                ModBlockEntities.STRUCTURE_VOID_BLOCK_ENTITY.get(),
                StructureVoidBlockEntityRenderer::new
        );
        // Save areas of nearby structure blocks, for the inside/outside outline colours.
        ClientTickEvent.CLIENT_POST.register(StructureAreas::tick);
        // Log the successful initialization
        Constants.LOGGER.info("Client-side components initialized for Structure Voidable");
    }
}
