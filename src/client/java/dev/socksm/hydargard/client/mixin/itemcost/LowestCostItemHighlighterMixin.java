package dev.socksm.hydargard.client.mixin.itemcost;

import dev.socksm.hydargard.client.features.itemcost.LowestCostItemHighlighter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class LowestCostItemHighlighterMixin {
    @Final
    @Shadow
    protected AbstractContainerMenu menu;

    @Shadow
    protected int leftPos;

    @Shadow
    protected int topPos;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void hydargard$drawLowestCostMarkers(GuiGraphicsExtractor graphics, CallbackInfo callbackInfo) {
        var player = Minecraft.getInstance().player;
        LowestCostItemHighlighter.INSTANCE.drawHighlights(
                menu.slots,
                player == null ? null : player.getInventory(),
                leftPos,
                topPos,
                graphics
        );
    }
}
