package dev.socksm.hygar.client.features.marknonclasscrafts

import dev.socksm.hygar.client.HyGarSettings
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.core.component.DataComponents
import net.minecraft.world.inventory.Slot

object NonClassCraftsMarker {
    fun drawMarkers(
        slots: List<Slot>,
        screenLeft: Int,
        screenTop: Int,
        guiGraphics: GuiGraphicsExtractor,
    ) {
        if (!HyGarSettings.alsoPutXOnNonCurrentClassCrafts) return

        val font = Minecraft.getInstance().font
        slots.asSequence()
            .filter(this::isItemNonClassCraft)
            .forEach { slot ->
                guiGraphics.text(font, "x", screenLeft + slot.x + 10, screenTop + slot.y + 8, 0xFFFFFF00.toInt())
            }
    }


    fun isItemNonClassCraft(slot: Slot): Boolean {
        val loreLines = slot.item.get(DataComponents.LORE)?.lines ?: return false
        for ([index, line] in loreLines.withIndex()) {
            if (line.string == ""
                && loreLines[index + 1].string == "WARNING!"
                && loreLines[index + 2].string == "Your class cannot use this item!"
                && loreLines[index + 3].string == ""
            )
                return true
        }
        return false
    }
}