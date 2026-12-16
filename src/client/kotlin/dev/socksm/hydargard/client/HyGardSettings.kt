package dev.socksm.hydargard.client

import net.fabricmc.loader.api.FabricLoader
import java.io.IOException
import java.nio.file.Files
import java.util.*

object HyGardSettings {
    private val configFile = FabricLoader.getInstance().configDir.resolve("hydargard.properties")

    const val DIM_BACKGROUND_IDENTIFIER = "dimBackground"
    const val HIGHLIGHT_LOWEST_COST_TRINKET_IN_INVENTORY_IDENTIFIER = "highlightLowestNonEquipmentCostInInventory"
    const val HIGHLIGHT_LOWEST_COST_EQUIPMENT_IN_INVENTORY_IDENTIFIER = "highlightLowestCostEquipmentInInventory"

    var dimBackground: Boolean = true
        private set
    var highlightLowestTrinketCostInInventory: Boolean = false
        private set
    var highlightLowestCostEquipmentInInventory: Boolean = false
        private set

    fun load() {
        if (!Files.exists(configFile)) return

        try {
            Files.newBufferedReader(configFile).use { reader ->
                val properties = Properties().apply { load(reader) }
                dimBackground = properties.booleanProperty(DIM_BACKGROUND_IDENTIFIER, true)
                highlightLowestTrinketCostInInventory = properties.booleanProperty(HIGHLIGHT_LOWEST_COST_TRINKET_IN_INVENTORY_IDENTIFIER, false)
                highlightLowestCostEquipmentInInventory = properties.booleanProperty(HIGHLIGHT_LOWEST_COST_EQUIPMENT_IN_INVENTORY_IDENTIFIER, false)
            }
        } catch (exception: IOException) {
            throw IllegalStateException("Could not load HydarGard settings from $configFile", exception)
        } catch (exception: IllegalArgumentException) {
            throw IllegalStateException("Invalid HydarGard setting in $configFile", exception)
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

    private fun save() {
        try {
            Files.createDirectories(configFile.parent)
            Files.newBufferedWriter(configFile).use { writer ->
                Properties().apply {
                    setProperty(DIM_BACKGROUND_IDENTIFIER, dimBackground.toString())
                    setProperty(HIGHLIGHT_LOWEST_COST_TRINKET_IN_INVENTORY_IDENTIFIER, highlightLowestTrinketCostInInventory.toString())
                    setProperty(HIGHLIGHT_LOWEST_COST_EQUIPMENT_IN_INVENTORY_IDENTIFIER, highlightLowestCostEquipmentInInventory.toString())
                }.store(writer, "HydarGard client settings")
            }
        } catch (exception: IOException) {
            throw IllegalStateException("Could not save HydarGard settings to $configFile", exception)
        }
    }

    private fun Properties.booleanProperty(name: String, default: Boolean): Boolean {
        val value = getProperty(name) ?: return default
        return value.toBooleanStrictOrNull()
            ?: throw IllegalArgumentException("Invalid Boolean value for '$name': $value")
    }
}
