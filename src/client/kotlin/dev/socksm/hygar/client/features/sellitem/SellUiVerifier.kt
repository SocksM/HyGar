package dev.socksm.hygar.client.features.sellitem

import dev.socksm.hygar.client.general.UiButtonVerifier
import net.minecraft.world.inventory.AbstractContainerMenu

object SellUiVerifier {
    const val ACTIVATED_GO_TO_SELL_UI_BUTTON_NAME = "󏿿Sell"
    val activatedGoToSellUiButtonLoreLines = listOf(
        "§7Sell items from your inventory for",
        "§7some extra cash!",
        "§7",
        "§7§aYou are here!",
    )

    fun isSellUi(
        menu: AbstractContainerMenu,
    ): Boolean {
        return UiButtonVerifier.isButton(menu.slots[36], ACTIVATED_GO_TO_SELL_UI_BUTTON_NAME, activatedGoToSellUiButtonLoreLines)
    }
}