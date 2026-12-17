package dev.socksm.hygar.client.mixin.lowestitemcost;

import dev.socksm.hygar.client.features.lowestitemcost.LowestCostItemHighlighter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// TODO should probably just merge this into the other mixin, but I don't know how to, it just doesnt active on inventory screens for some reason. I think it has to do with the fact that InventoryScreen is a subclass of AbstractContainerScreen, but I don't know how to fix it.
@Mixin(InventoryScreen.class)
public abstract class LowestCostItemHighlighterInventoryMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void hygar$drawLowestCostMarkers(GuiGraphicsExtractor graphics, CallbackInfo callbackInfo) {
        var player = Minecraft.getInstance().player;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var accessor = (AbstractContainerScreenAccessor) this;
        LowestCostItemHighlighter.INSTANCE.drawHighlights(
                screen.getMenu().slots,
                player == null ? null : player.getInventory(),
                accessor.hygar$getLeftPos(),
                accessor.hygar$getTopPos(),
                graphics
        );
    }
}
