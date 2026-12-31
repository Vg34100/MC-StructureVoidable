package net.vg.structurevoidable.client.gui.screen.option;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.vg.structurevoidable.config.SettingsDraft;

public class ClientOptionScreen extends StructureVoidOptionsScreen {
    private final SettingsDraft draft = new SettingsDraft();

    public ClientOptionScreen(Screen parent) {
        super(parent, Component.translatable("config.general.title"));
    }

    private net.minecraft.client.gui.components.EditBox customBlock;

    @Override
    protected Component extraLabel() { return Component.translatable("config.custom.block"); }

    @Override
    protected net.minecraft.client.gui.components.EditBox extraBox() {
        if (customBlock == null) {
            customBlock = new net.minecraft.client.gui.components.EditBox(Minecraft.getInstance().font, 0, 0, 200, 20, Component.translatable("config.custom.block"));
            customBlock.setMaxLength(128);
            customBlock.setValue(draft.customBlock);
            customBlock.setResponder(value -> draft.customBlock = value.trim());
            customBlock.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("tooltip.custom.block")));
        }
        return customBlock;
    }

    @Override
    protected boolean hasDraft() { return true; }

    @Override
    protected void addOptions() {
        list.addSmall(new OptionInstance<?>[]{
                ConfigOptions.bool("config.barrier.behavior", draft.barrierBehavior, value -> draft.barrierBehavior = value),
                ConfigOptions.bool("config.outline.always.visible", draft.outlineVisible, value -> draft.outlineVisible = value),
                ConfigOptions.choice("config.outline.size", "outline.size.", List.of("none", "small", "medium", "large"),
                        draft.outlineSize, value -> draft.outlineSize = value),
                ConfigOptions.bool("config.full.block.render", draft.fullBlockRender, value -> draft.fullBlockRender = value),
                ConfigOptions.choice("config.outline.color", "outline.color.", List.of("default", "void", "barrier"),
                        draft.outlineColor, value -> draft.outlineColor = value),
                ConfigOptions.bool("config.display.block", draft.displayBlock, value -> draft.displayBlock = value),
                ConfigOptions.choice("config.block.type", "block.type.", net.vg.structurevoidable.render.DisplayBlocks.TYPES,
                        draft.blockType, value -> draft.blockType = value),
                ConfigOptions.bool("config.holding.shows.outline", draft.holdingShowsOutline, value -> draft.holdingShowsOutline = value),
                ConfigOptions.bool("config.save.area.colors", draft.saveAreaColors, value -> draft.saveAreaColors = value),
                ConfigOptions.choice("config.outline.range", "outline.range.", List.of("short", "medium", "far"),
                        draft.outlineRange, value -> draft.outlineRange = value)
        });
    }

    @Override
    protected void saveChanges() {
        try { draft.save(); }
        catch (IOException failure) { throw new UncheckedIOException(failure); }
    }
}
