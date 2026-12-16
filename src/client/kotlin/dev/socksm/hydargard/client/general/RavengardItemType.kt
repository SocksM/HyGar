package dev.socksm.hydargard.client.general

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack

enum class RavengardItemType {
    ACCESSORY,
    ARMOR,
    CONSUMABLE,
    WEAPON,
    TRINKET,
    UNKNOWN,
    ;

    fun isEquipment(): Boolean {
        return this in listOf(ACCESSORY, ARMOR, WEAPON)
    }

    companion object {
        // TODO extract the item type from the item id or the lore instead of the model string, since the model string can be changed by resource packs
        fun fromItem(item: ItemStack): RavengardItemType {
            val modelString = item.get(DataComponents.ITEM_MODEL)?.toString() ?: return UNKNOWN

            return when {
                "hypixel_ravengard:item/accessories/" in modelString -> ACCESSORY
                "hypixel_ravengard:item/armor/" in modelString -> ARMOR
                "hypixel_ravengard:item/consumables/" in modelString -> CONSUMABLE
                "hypixel_ravengard:item/weapons/" in modelString -> WEAPON
                "hypixel_ravengard:item/gameplay/trinkets/" in modelString -> TRINKET
                else -> UNKNOWN
            }
        }
    }
}