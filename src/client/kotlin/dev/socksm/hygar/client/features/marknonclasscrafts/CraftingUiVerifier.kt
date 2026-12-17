package dev.socksm.hygar.client.features.marknonclasscrafts

import dev.socksm.hygar.client.general.UiButtonVerifier
import net.minecraft.world.inventory.AbstractContainerMenu

object CraftingUiVerifier {
    const val GO_TO_CRAFTING_UI_BUTTON_ITEM_NAME = "󏿿Sell Items"
    val goToCraftingUiLoreLines = listOf(
        "§7Click an item in your inventory to add",
        "§7it to the items to sell!",
        "",
        "§4You're already here!",
    )

    fun isCraftingUi(
        menu: AbstractContainerMenu,
    ): Boolean {
        return UiButtonVerifier.isButton(
            menu.slots[9],
            GO_TO_CRAFTING_UI_BUTTON_ITEM_NAME,
            goToCraftingUiLoreLines,
        )
    }
}