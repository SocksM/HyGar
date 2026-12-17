package dev.socksm.hygar.client.features.lowestitemcost

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemInstance

object ItemCostExtractor {
    private val costPattern = Regex("""^👑(\d+) Crowns$""")

    fun extractCost(item: ItemInstance): Long? {
        val lore = item.get(DataComponents.LORE) ?: return null
        return lore.lines().reversed().asSequence().map { line ->
            return@map costPattern.find(line.string)
                ?.groupValues
                ?.get(1)
                ?.toLongOrNull()
        }.filterNotNull().firstOrNull()
    }
}
