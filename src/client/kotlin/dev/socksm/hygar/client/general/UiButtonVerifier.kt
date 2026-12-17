package dev.socksm.hygar.client.general

import net.minecraft.core.component.DataComponents
import net.minecraft.world.inventory.Slot

object UiButtonVerifier {
    fun isButton(
        slot: Slot,
        itemName: String,
        loreLines: List<String>,
    ): Boolean {
        val item = slot.item

        val name = item.get(DataComponents.CUSTOM_NAME) ?: return false
        if (name.string != itemName) return false

        val lore = item.get(DataComponents.LORE) ?: return false
        return lore.lines().map { it.string } == loreLines
    }
}
