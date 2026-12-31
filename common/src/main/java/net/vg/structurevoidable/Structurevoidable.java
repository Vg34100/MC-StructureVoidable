package net.vg.structurevoidable;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.vg.structurevoidable.block.entity.ModBlockEntities;
import net.vg.structurevoidable.command.AuditCommand;
import net.vg.structurevoidable.config.ModConfigs;

public final class Structurevoidable {
    public static final String MOD_ID = Constants.MOD_ID;

    public static void init() {
        // Write common init code here.

        // Log the initialization message with mod name and version
        Constants.LOGGER.info("Initialized Mod: {} v{}", Constants.MOD_NAME, Constants.MOD_VERSION);

        // Write common init code here.
        Constants.LOGGER.info("Registering configurations...");
        ModConfigs.registerConfigs();

        // Register block entities
        Constants.LOGGER.info("Registering block entities...");
        ModBlockEntities.register();

        // /structurevoidable audit: works in single player and on servers that have the mod.
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> {
            AuditCommand.register(dispatcher);
            net.vg.structurevoidable.command.VoidFillCommand.register(dispatcher);
        });

    }
}
