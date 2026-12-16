package dev.socksm.hydargard.client.mixin.itemcost;

import dev.socksm.hydargard.client.features.itemcost.LowestCostItemHighlighter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class LowestCostItemHighlighterInventoryMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void hydargard$drawLowestCostMarkers(GuiGraphicsExtractor graphics, CallbackInfo callbackInfo) {
        var player = Minecraft.getInstance().player;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var accessor = (AbstractContainerScreenAccessor) this;
        LowestCostItemHighlighter.INSTANCE.drawHighlights(
                screen.getMenu().slots,
                player == null ? null : player.getInventory(),
                accessor.hydargard$getLeftPos(),
                accessor.hydargard$getTopPos(),
                graphics
        );
    }
}
