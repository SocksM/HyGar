package dev.socksm.hygar.client

import net.fabricmc.loader.api.FabricLoader
import java.io.IOException
import java.nio.file.Files
import java.util.*

object HyGarSettings {
    private val configFile = FabricLoader.getInstance().configDir.resolve("hygar.properties")

    const val DIM_BACKGROUND_IDENTIFIER = "dimBackground"
    const val HIGHLIGHT_LOWEST_COST_TRINKET_IN_INVENTORY_IDENTIFIER = "highlightLowestNonEquipmentCostInInventory"
    const val HIGHLIGHT_LOWEST_COST_EQUIPMENT_IN_INVENTORY_IDENTIFIER = "highlightLowestCostEquipmentInInventory"
    const val HIGHLIGHT_SELLABLE_ITEMS_IN_SELL_UI_IDENTIFIER = "highlightSellableItemsInSellUI"
    const val ALSO_PUT_X_ON_NON_CURRENT_CLASS_CRAFTS_IDENTIFIER = "alsoPutXOnNonCurrentClassCrafts"

    var dimBackground: Boolean = true
        private set
    var highlightLowestTrinketCostInInventory: Boolean = false
        private set
    var highlightLowestCostEquipmentInInventory: Boolean = false
        private set
    var highlightSellableItemsInSellUI: Boolean = false
        private set
    var alsoPutXOnNonCurrentClassCrafts: Boolean = false
        private set

    fun load() {
        if (!Files.exists(configFile)) return

        try {
            Files.newBufferedReader(configFile).use { reader ->
                val properties = Properties().apply { load(reader) }
                dimBackground = properties.booleanProperty(DIM_BACKGROUND_IDENTIFIER, true)
                highlightLowestTrinketCostInInventory = properties.booleanProperty(HIGHLIGHT_LOWEST_COST_TRINKET_IN_INVENTORY_IDENTIFIER, false)
                highlightLowestCostEquipmentInInventory = properties.booleanProperty(HIGHLIGHT_LOWEST_COST_EQUIPMENT_IN_INVENTORY_IDENTIFIER, false)
                highlightSellableItemsInSellUI = properties.booleanProperty(HIGHLIGHT_SELLABLE_ITEMS_IN_SELL_UI_IDENTIFIER, false)
                alsoPutXOnNonCurrentClassCrafts = properties.booleanProperty(ALSO_PUT_X_ON_NON_CURRENT_CLASS_CRAFTS_IDENTIFIER, false)
            }
        } catch (exception: IOException) {
            throw IllegalStateException("Could not load HyGar settings from $configFile", exception)
        } catch (exception: IllegalArgumentException) {
            throw IllegalStateException("Invalid HyGar setting in $configFile", exception)
        }
    }

    fun toggleDimBackground() {
        dimBackground = !dimBackground
        save()
    }

    fun toggleHighlightLowestTrinketCostInInventory() {
        highlightLowestTrinketCostInInventory = !highlightLowestTrinketCostInInventory
        save()
    }

    fun toggleHighlightLowestCostEquipmentInInventory() {
        highlightLowestCostEquipmentInInventory = !highlightLowestCostEquipmentInInventory
        save()
    }

    fun toggleHighlightSellableItemsInSellUI() {
        highlightSellableItemsInSellUI = !highlightSellableItemsInSellUI
        save()
    }

    fun toggleAlsoPutXOnNonCurrentClassCrafts() {
        alsoPutXOnNonCurrentClassCrafts = !alsoPutXOnNonCurrentClassCrafts
        save()
    }

    private fun save() {
        try {
            Files.createDirectories(configFile.parent)
            Files.newBufferedWriter(configFile).use { writer ->
                Properties().apply {
                    setProperty(DIM_BACKGROUND_IDENTIFIER, dimBackground.toString())
                    setProperty(HIGHLIGHT_LOWEST_COST_TRINKET_IN_INVENTORY_IDENTIFIER, highlightLowestTrinketCostInInventory.toString())
                    setProperty(HIGHLIGHT_LOWEST_COST_EQUIPMENT_IN_INVENTORY_IDENTIFIER, highlightLowestCostEquipmentInInventory.toString())
                    setProperty(HIGHLIGHT_SELLABLE_ITEMS_IN_SELL_UI_IDENTIFIER, highlightSellableItemsInSellUI.toString())
                    setProperty(ALSO_PUT_X_ON_NON_CURRENT_CLASS_CRAFTS_IDENTIFIER, alsoPutXOnNonCurrentClassCrafts.toString())
                }.store(writer, "HyGar client settings")
            }
        } catch (exception: IOException) {
            throw IllegalStateException("Could not save HyGar settings to $configFile", exception)
        }
    }

    private fun Properties.booleanProperty(name: String, default: Boolean): Boolean {
        val value = getProperty(name) ?: return default
        return value.toBooleanStrictOrNull()
            ?: throw IllegalArgumentException("Invalid Boolean value for '$name': $value")
    }
}
