package net.vg.structurevoidable.client.gui.screen.option;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.layouts.LinearLayout;
//? } else {
/*import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.OptionsList;
*///? }
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.vg.structurevoidable.Constants;

/** Vanilla layout and explicit draft/save lifecycle, shared by the existing pages. */
public abstract class StructureVoidOptionsScreen extends OptionsSubScreen {
    private Button done;

    protected StructureVoidOptionsScreen(Screen parent, Component title) {
        super(parent, Minecraft.getInstance().options, title);
    }

    protected boolean hasDraft() { return false; }
    /** An optional labelled text box shown above Done/Cancel (vanilla options lists only hold options). */
    protected net.minecraft.client.gui.components.EditBox extraBox() { return null; }
    protected Component extraLabel() { return Component.empty(); }
    protected void saveChanges() {}

    //? if <1.21 {
    /*protected OptionsList list;

    @Override
    protected void init() {
        var box = extraBox();
        list = new OptionsList(minecraft, width, height, 32, height - 32 - (box != null ? 24 : 0), 25);
        addWidget(list);
        addOptions();
        if (box != null) {
            int labelWidth = font.width(extraLabel()) + 6;
            addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(width / 2 - 155, height - 51 + 6, labelWidth, 9, extraLabel(), font));
            box.setX(width / 2 - 155 + labelWidth);
            box.setY(height - 51);
            box.setWidth(310 - labelWidth);
            addRenderableWidget(box);
        }
        done = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - (hasDraft() ? 155 : 100), height - 27, hasDraft() ? 150 : 200, 20).build());
        if (hasDraft()) addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel())
                .bounds(width / 2 + 5, height - 27, 150, 20).build());
    }

    protected abstract void addOptions();

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        basicListRender(graphics, list, mouseX, mouseY, delta);
    }
    *///? } else {
    @Override
    protected void addFooter() {
        var box = extraBox();
        LinearLayout footer;
        if (box != null) {
            layout.setFooterHeight(57);
            var column = layout.addToFooter(LinearLayout.vertical().spacing(4));
            var row = column.addChild(LinearLayout.horizontal().spacing(6));
            int labelWidth = font.width(extraLabel());
            row.addChild(new net.minecraft.client.gui.components.StringWidget(labelWidth, 20, extraLabel(), font));
            box.setWidth(310 - labelWidth - 6);
            row.addChild(box);
            footer = column.addChild(LinearLayout.horizontal().spacing(8));
        } else {
            footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        }
        done = footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .width(hasDraft() ? 150 : 200).build());
        if (hasDraft()) footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel()).width(150).build());
    }
    //? }

    protected void addNavigationButtons(List<AbstractWidget> buttons) {
        //? if >=1.21 {
        list.addSmall(buttons);
        //? } else {
        /*for (int index = 0; index < buttons.size(); index++) {
            AbstractWidget button = buttons.get(index);
            button.setX(width / 2 - 155 + (index % 2) * 160);
            button.setY(45 + (index / 2) * 25);
            addRenderableWidget(button);
        }
        *///? }
    }

    @Override
    public void onClose() {
        if (hasDraft()) {
            //? if >=1.21 {
            if (list != null) list.applyUnsavedChanges();
            //? }
            try { saveChanges(); }
            catch (RuntimeException failure) {
                Constants.LOGGER.error("Could not save StructureVoidable settings", failure);
                if (done != null) done.setMessage(Component.translatable("config.save.failed"));
                return;
            }
        }
        super.onClose();
    }

    private void cancel() { super.onClose(); }
}
