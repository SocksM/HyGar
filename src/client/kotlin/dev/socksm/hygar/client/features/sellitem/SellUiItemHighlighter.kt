package dev.socksm.hygar.client.features.sellitem

import dev.socksm.hygar.client.HyGarSettings
import dev.socksm.hygar.client.general.RavengardItemType
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu

object SellUiItemHighlighter {
    fun drawHighlights(
        menu: AbstractContainerMenu,
        playerInventory: Inventory?,
        screenLeft: Int,
        screenTop: Int,
        guiGraphics: GuiGraphicsExtractor,
    ) {
        if (!HyGarSettings.highlightSellableItemsInSellUI || playerInventory == null) return
        if (!SellUiVerifier.isSellUi(menu)) return

        menu.slots.asSequence()
            .filter { it.container === playerInventory }
            .filter { RavengardItemType.fromItem(it.item) == RavengardItemType.TRINKET }
            .forEach { slot ->
                guiGraphics.outline(
                    slot.x + screenLeft,
                    slot.y + screenTop,
                    16,
                    16,
                    0xFF00FF00.toInt(),
                )
            }
    }
}