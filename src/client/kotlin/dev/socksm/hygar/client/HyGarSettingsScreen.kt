package dev.socksm.hygar.client

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import java.util.EnumMap
import kotlin.math.max
import kotlin.math.min

class HyGarSettingsScreen : Screen(Component.literal("HyGar Settings")) {
    private enum class Category(val label: String) {
        ALL("All settings"),
        GENERAL("General"),
        INTERFACE("Interface"),
        INVENTORY("Inventory"),
    }

    private data class SettingEntry(
        val name: String,
        val description: String,
        val category: Category,
        val enabled: () -> Boolean,
        val toggle: () -> Unit,
    )

    private val settings = listOf(
        SettingEntry(
            "Dim game background",
            "Darken the world behind this menu.",
            Category.INTERFACE,
            { HyGarSettings.dimBackground },
            HyGarSettings::toggleDimBackground,
        ),
        SettingEntry(
            "Highlight lowest-cost equipment",
            "Mark the lowest-cost equipment item in your inventory with a yellow $.",
            Category.INVENTORY,
            { HyGarSettings.highlightLowestCostEquipmentInInventory },
            HyGarSettings::toggleHighlightLowestCostEquipmentInInventory,
        ),
        SettingEntry(
            "Highlight lowest-cost trinket",
            "Mark the lowest-cost trinket item in your inventory with a red $.",
            Category.INVENTORY,
            { HyGarSettings.highlightLowestTrinketCostInInventory },
            HyGarSettings::toggleHighlightLowestTrinketCostInInventory,
        ),
        SettingEntry(
            "Highlight sellable items in Sell UI's",
            "Mark items that can be sold in the Sell UI with a green box around the item.",
            Category.INVENTORY,
            { HyGarSettings.highlightSellableItemsInSellUI },
            HyGarSettings::toggleHighlightSellableItemsInSellUI,
        ),
        SettingEntry(
            "Put an 'x' non-current class crafts",
            "Mark crafts that are not for your current class with a yellow 'x'. Similar to how the game marks crafts you currently cant do.",
            Category.INVENTORY,
            { HyGarSettings.alsoPutXOnNonCurrentClassCrafts },
            HyGarSettings::toggleAlsoPutXOnNonCurrentClassCrafts,
        ),
    )

    private var selectedCategory = Category.ALL
    private var searchBox: EditBox? = null
    private val categoryButtons = EnumMap<Category, Button>(Category::class.java)
    private var scrollOffset = 0
    private var panelX = 0
    private var panelY = 0
    private var panelWidth = 0
    private var panelHeight = 0
    private var settingsX = 0
    private var settingsY = 0
    private var settingsWidth = 0
    private var settingsHeight = 0

    override fun init() {
        panelWidth = min(640, width - 32)
        panelHeight = min(390, height - 32)
        panelX = (width - panelWidth) / 2
        panelY = (height - panelHeight) / 2

        val sidebarWidth = 156
        settingsX = panelX + sidebarWidth + 18
        settingsY = panelY + 92
        settingsWidth = panelWidth - sidebarWidth - 36
        settingsHeight = panelHeight - 142

        Category.entries.forEachIndexed { index, category ->
            val categoryButton = Button.builder(categoryButtonLabel(category)) {
                selectedCategory = category
                scrollOffset = 0
                refreshCategoryButtons()
            }.bounds(panelX + 12, panelY + 42 + index * 30, sidebarWidth - 24, 24).build()
            categoryButtons[category] = categoryButton
            addRenderableWidget(categoryButton)
        }

        searchBox = EditBox(
            font,
            settingsX,
            panelY + 48,
            settingsWidth,
            26,
            Component.literal("Search settings"),
        ).apply {
            setHint(Component.literal("Search settings..."))
        }
        addRenderableWidget(searchBox!!)

        addRenderableWidget(
            Button.builder(Component.literal("Done")) {
                onClose()
            }.bounds(panelX + panelWidth - 92, panelY + panelHeight - 34, 80, 22).build(),
        )
    }

    override fun extractBackground(guiGraphics: GuiGraphicsExtractor) {
        if (HyGarSettings.dimBackground) {
            extractTransparentBackground(guiGraphics)
        }
    }

    override fun extractRenderState(guiGraphics: GuiGraphicsExtractor) {
        guiGraphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF0181A20.toInt())
        guiGraphics.fill(panelX, panelY, panelX + panelWidth, panelY + 34, 0xFF252832.toInt())
        guiGraphics.fill(panelX + 1, panelY + 34, panelX + 2, panelY + panelHeight - 1, 0xFF606A84.toInt())

        guiGraphics.text(font, title, panelX + 14, panelY + 12, 0xFFFFFFFF.toInt())
        guiGraphics.text(
            font,
            selectedCategory.label,
            settingsX,
            panelY + 36,
            0xFFFFFFFF.toInt(),
        )

        drawSettings(guiGraphics)
        super.extractRenderState(guiGraphics)
    }

    override fun mouseClicked(
        event: MouseButtonEvent,
        doubleClick: Boolean,
    ): Boolean {
        if (super.mouseClicked(event, doubleClick)) return true
        if (!event.isLeftMouse() || event.x() < settingsX || event.x() > settingsX + settingsWidth) return false

        val rowHeight = rowHeight()
        val index = ((event.y().toInt() - settingsY) / rowHeight) + scrollOffset
        val visible = filteredSettings()
        if (event.y().toInt() !in settingsY until settingsY + settingsHeight || index !in visible.indices) return false

        visible[index].toggle()
        refreshCategoryButtons()
        return true
    }

    override fun mouseScrolled(
        mouseX: Double,
        mouseY: Double,
        horizontalAmount: Double,
        verticalAmount: Double,
    ): Boolean {
        if (mouseX < settingsX || mouseX > settingsX + settingsWidth ||
            mouseY < settingsY || mouseY > settingsY + settingsHeight
        ) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
        }

        val visibleRows = max(1, settingsHeight / rowHeight())
        val maximumOffset = max(0, filteredSettings().size - visibleRows)
        scrollOffset = (scrollOffset - verticalAmount.toInt()).coerceIn(0, maximumOffset)
        return true
    }

    private fun drawSettings(guiGraphics: GuiGraphicsExtractor) {
        val filtered = filteredSettings()
        val rowHeight = rowHeight()
        val visibleRows = max(1, settingsHeight / rowHeight)
        val maximumOffset = max(0, filtered.size - visibleRows)
        scrollOffset = scrollOffset.coerceIn(0, maximumOffset)

        if (filtered.isEmpty()) {
            guiGraphics.text(font, "No settings found.", settingsX, settingsY + 8, 0xFFB8C0D4.toInt())
            return
        }

        filtered.drop(scrollOffset).take(visibleRows).forEachIndexed { visibleIndex, setting ->
            val y = settingsY + visibleIndex * rowHeight
            guiGraphics.fill(
                settingsX,
                y,
                settingsX + settingsWidth,
                y + rowHeight - 2,
                0xFF242832.toInt(),
            )
            guiGraphics.text(font, setting.name, settingsX + 10, y + 7, 0xFFFFFFFF.toInt())

            guiGraphics.text(
                font,
                setting.description,
                settingsX + 10,
                y + 22,
                0xFFADB5C8.toInt(),
            )

            val stateColor = if (setting.enabled()) 0xFF62D394.toInt() else 0xFF858B99.toInt()
            val stateText = if (setting.enabled()) "ON" else "OFF"
            val switchWidth = 32
            val switchX = settingsX + settingsWidth - switchWidth - 10
            guiGraphics.fill(switchX, y + 6, switchX + switchWidth, y + rowHeight - 8, stateColor)
            guiGraphics.centeredText(
                font,
                stateText,
                switchX + switchWidth / 2,
                y + rowHeight / 2 - 4,
                0xFF101218.toInt(),
            )
        }

        if (filtered.size > visibleRows) {
            guiGraphics.text(
                font,
                "${scrollOffset + 1}-${min(scrollOffset + visibleRows, filtered.size)} of ${filtered.size}",
                settingsX,
                panelY + panelHeight - 28,
                0xFFADB5C8.toInt(),
            )
        }
    }

    private fun filteredSettings(): List<SettingEntry> {
        val query = searchBox?.value?.trim()?.lowercase().orEmpty()
        return settings.filter { (val name, val description, val category) ->
            (selectedCategory == Category.ALL || category == selectedCategory) &&
                    (query.isEmpty() || name.lowercase().contains(query) ||
                            description.lowercase().contains(query))
        }
    }

    private fun categoryButtonLabel(category: Category): Component {
        val count = if (category == Category.ALL) settings.size else settings.count { it.category == category }
        val selected = if (category == selectedCategory) "> " else "  "
        return Component.literal(selected + category.label + " ($count)")
    }

    private fun refreshCategoryButtons() {
        categoryButtons.forEach { [category, button] ->
            button.message = categoryButtonLabel(category)
        }
    }

    private fun rowHeight(): Int = 40
}
