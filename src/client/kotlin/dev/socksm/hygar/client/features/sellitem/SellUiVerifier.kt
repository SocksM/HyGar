package dev.socksm.hygar.client.features.sellitem

import net.minecraft.core.component.DataComponents
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.Slot

object SellUiVerifier {
    const val SELL_BUTTON_ITEM_NAME = "󏿿Sell Items"
    val sellButtonLoreLines = listOf(
        "§7Click an item in your inventory to add",
        "§7it to the items to sell!",
    )

    fun isSellUi(
        menu: AbstractContainerMenu,
    ): Boolean {
        return isSellButton(menu.slots[50])
                && isSellButton(menu.slots[51])
                && isSellButton(menu.slots[52])
    }

    fun isSellButton(
        slot: Slot,
    ): Boolean {
        val item = slot.item

        val name = item.get(DataComponents.CUSTOM_NAME) ?: return false
        if (name.string != SELL_BUTTON_ITEM_NAME) return false

        val lore = item.get(DataComponents.LORE) ?: return false
        val loreLines = lore.lines()
        if (loreLines.size != sellButtonLoreLines.size) return false
        for ([index, line] in loreLines.withIndex()) {
            if (line.string != sellButtonLoreLines[index]) return false
        }
        return true
    }
}