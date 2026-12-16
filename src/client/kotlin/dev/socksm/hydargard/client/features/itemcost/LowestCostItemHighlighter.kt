package dev.socksm.hydargard.client.features.itemcost

import dev.socksm.hydargard.client.HyGardSettings
import dev.socksm.hydargard.client.general.RavengardItemType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot

object LowestCostItemHighlighter {
    private data class PricedSlot(
        val slot: Slot,
        val cost: Long,
        val itemType: RavengardItemType
    )

    fun drawHighlights(
        slots: List<Slot>,
        playerInventory: Inventory?,
        screenLeft: Int,
        screenTop: Int,
        guiGraphics: GuiGraphicsExtractor
    ) {
        val highlightEquipment = HyGardSettings.highlightLowestCostEquipmentInInventory
        val highlightNonEquipment = HyGardSettings.highlightLowestTrinketCostInInventory
        if ((!highlightEquipment && !highlightNonEquipment) || playerInventory == null) return

        val pricedSlots = slots.withIndex().mapNotNull { [_, slot] ->
            if (slot.container !== playerInventory) return@mapNotNull null
            if (slot.containerSlot in 9..12 || slot.containerSlot in 36..40) {
                return@mapNotNull null
            }

            val item = slot.item
            if (item.isEmpty) return@mapNotNull null

            val cost = ItemCostExtractor.extractCost(item) ?: return@mapNotNull null
            PricedSlot(slot, cost, RavengardItemType.fromItem(item))
        }

        val lowestEquipmentCost = if (highlightEquipment) {
            pricedSlots.asSequence()
                .filter { it.itemType.isEquipment() }
                .minOfOrNull { it.cost }
        } else {
            null
        }
        val lowestTrinketCost = if (highlightNonEquipment) {
            pricedSlots.asSequence()
                .filter { it.itemType == RavengardItemType.TRINKET }
                .minOfOrNull { it.cost }
        } else {
            null
        }

        val font = Minecraft.getInstance().font
        pricedSlots.forEach { (slot, cost, itemType) ->
            val color = when {
                itemType.isEquipment() && cost == lowestEquipmentCost -> 0xFFFFFF00.toInt()
                itemType == RavengardItemType.TRINKET && cost == lowestTrinketCost -> 0xFFFF4040.toInt()
                else -> return@forEach
            }
            guiGraphics.text(font, "$", screenLeft + slot.x + 10, screenTop + slot.y + 1, color)
        }
    }
}
