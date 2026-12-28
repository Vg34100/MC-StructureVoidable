package net.vg.structurevoidable.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.vg.structurevoidable.config.ModConfigs;
import net.vg.structurevoidable.render.VoidVisibility;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Barrier behaviour: vanilla shows barrier/light markers only in creative with the item in the
 * main hand. Structure voids get the same markers whenever either hand holds one, in any game
 * mode (adventure-map and datapack testing happens outside creative too).
 */
@Mixin(ClientLevel.class)
public class ClientLevelMixin {

    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "getMarkerParticleTarget", at = @At("HEAD"), cancellable = true)
    private void injectStructureVoidParticle(CallbackInfoReturnable<Block> cir) {
        if (!ModConfigs.BARRIER_BEHAVIOR || this.minecraft.gameMode == null || this.minecraft.player == null) return;
        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) return;
        // Holding a barrier or light block keeps vanilla's own marker.
        if (this.minecraft.player.getMainHandItem().is(Blocks.BARRIER.asItem())
                || this.minecraft.player.getMainHandItem().is(Blocks.LIGHT.asItem())) return;
        if (VoidVisibility.holdingVoid(this.minecraft.player)) {
            cir.setReturnValue(Blocks.STRUCTURE_VOID);
        }
    }
}
