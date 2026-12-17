package dev.socksm.hygar.client

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.util.FormattedCharSequence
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

    private data class SettingLayout(
        val setting: SettingEntry,
        val descriptionLines: List<FormattedCharSequence>,
        val height: Int,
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

        val layouts = settingLayouts(filteredSettings())
        val clickY = event.y().toInt()
        if (clickY !in settingsY until settingsY + settingsHeight) return false

        var rowY = settingsY
        val clickedSetting = layouts.drop(scrollOffset).firstOrNull { layout ->
            val matches = clickY in rowY until rowY + layout.height
            rowY += layout.height
            matches
        }?.setting ?: return false

        clickedSetting.toggle()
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

        val maximumOffset = maximumScrollOffset(settingLayouts(filteredSettings()))
        scrollOffset = (scrollOffset - verticalAmount.toInt()).coerceIn(0, maximumOffset)
        return true
    }

    private fun drawSettings(guiGraphics: GuiGraphicsExtractor) {
        val layouts = settingLayouts(filteredSettings())
        val maximumOffset = maximumScrollOffset(layouts)
        scrollOffset = scrollOffset.coerceIn(0, maximumOffset)

        if (layouts.isEmpty()) {
            guiGraphics.text(font, "No settings found.", settingsX, settingsY + 8, 0xFFB8C0D4.toInt())
            return
        }

        var y = settingsY
        var lastVisibleIndex = scrollOffset - 1
        for ([visibleIndex, layout] in layouts.drop(scrollOffset).withIndex()) {
            if (y + layout.height > settingsY + settingsHeight) break

            guiGraphics.fill(
                settingsX,
                y,
                settingsX + settingsWidth,
                y + layout.height - 2,
                0xFF242832.toInt(),
            )
            guiGraphics.text(font, layout.setting.name, settingsX + 10, y + 7, 0xFFFFFFFF.toInt())

            layout.descriptionLines.forEachIndexed { lineIndex, line ->
                guiGraphics.text(font, line, settingsX + 10, y + 22 + lineIndex * font.lineHeight, 0xFFADB5C8.toInt())
            }

            val stateColor = if (layout.setting.enabled()) 0xFF62D394.toInt() else 0xFF858B99.toInt()
            val stateText = if (layout.setting.enabled()) "ON" else "OFF"
            val switchWidth = 32
            val switchX = settingsX + settingsWidth - switchWidth - 10
            guiGraphics.fill(switchX, y + 6, switchX + switchWidth, y + layout.height - 8, stateColor)
            guiGraphics.centeredText(
                font,
                stateText,
                switchX + switchWidth / 2,
                y + layout.height / 2 - 4,
                0xFF101218.toInt(),
            )
            y += layout.height
            lastVisibleIndex = scrollOffset + visibleIndex
        }

        if (maximumOffset > 0) {
            guiGraphics.text(
                font,
                "${scrollOffset + 1}-${lastVisibleIndex + 1} of ${layouts.size}",
                settingsX,
                panelY + panelHeight - 28,
                0xFFADB5C8.toInt(),
            )
        }
    }

    private fun settingLayouts(filtered: List<SettingEntry>): List<SettingLayout> {
        val switchX = settingsX + settingsWidth - 32 - 10
        val descriptionWidth = max(1, switchX - (settingsX + 10) - 12)
        return filtered.map { setting ->
            val lines = font.split(Component.literal(setting.description), descriptionWidth)
            val height = max(40, 22 + lines.size * font.lineHeight + 8)
            SettingLayout(setting, lines, height)
        }
    }

    private fun maximumScrollOffset(layouts: List<SettingLayout>): Int {
        var remainingHeight = layouts.sumOf { it.height }
        var offset = 0
        while (offset < layouts.size && remainingHeight > settingsHeight) {
            remainingHeight -= layouts[offset].height
            offset++
        }
        return offset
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
}
