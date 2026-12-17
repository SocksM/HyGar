package dev.socksm.hygar.client.features.sellitem

import dev.socksm.hygar.client.general.UiButtonVerifier
import net.minecraft.world.inventory.AbstractContainerMenu

object SellUiVerifier {
    const val SELL_BUTTON_ITEM_NAME = "󏿿Sell Items"
    val sellButtonLoreLines = listOf(
        "§7Click an item in your inventory to add",
        "§7it to the items to sell!",
    )

    fun isSellUi(
        menu: AbstractContainerMenu,
    ): Boolean {
        return UiButtonVerifier.isButton(menu.slots[50], SELL_BUTTON_ITEM_NAME, sellButtonLoreLines)
                && UiButtonVerifier.isButton(menu.slots[51], SELL_BUTTON_ITEM_NAME, sellButtonLoreLines)
                && UiButtonVerifier.isButton(menu.slots[52], SELL_BUTTON_ITEM_NAME, sellButtonLoreLines)
    }
}