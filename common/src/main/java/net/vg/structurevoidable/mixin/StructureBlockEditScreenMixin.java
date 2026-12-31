package net.vg.structurevoidable.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.vg.structurevoidable.client.AreaCounts;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The structure block's own Save screen shows the same "Voids / Air / Blocks" line as Jade, under the
 * title, so you see before pressing Save whether the structure will clear terrain. Counts the area as
 * it is saved on the block (edited fields count after Done).
 */
@Mixin(StructureBlockEditScreen.class)
public abstract class StructureBlockEditScreenMixin extends Screen {
    @Shadow @Final private StructureBlockEntity structure;

    protected StructureBlockEditScreenMixin(Component title) {
        super(title);
    }

    private Component structurevoidable$counts() {
        if (structure.getMode() != StructureMode.SAVE) return null;
        int[] counts = AreaCounts.get(Minecraft.getInstance().level, structure);
        if (counts == null) return null;
        var line = Component.translatable("jade.structurevoidable.structure_counts", counts[0], counts[1], counts[2]);
        return counts[0] == 0 && counts[1] > 0 ? line.withStyle(ChatFormatting.GOLD) : line.withStyle(ChatFormatting.GRAY);
    }

    //? if >=26.1 {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void structurevoidable$drawCounts(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Component line = structurevoidable$counts();
        if (line != null) graphics.centeredText(this.font, line, this.width / 2, 20, 0xFFFFFFFF);
    }
    //? } else {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void structurevoidable$drawCounts(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Component line = structurevoidable$counts();
        if (line != null) graphics.drawCenteredString(this.font, line, this.width / 2, 20, 0xFFFFFF);
    }
    *///? }
}
