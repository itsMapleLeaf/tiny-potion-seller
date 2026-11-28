package game.data

import godot.common.extensions.convertToTitleCase


enum class Ingredient(val magimins: MagiminCounts) : InventoryItem {
    Feyberry(magiminCounts(a = 6)),
    MandrakeRoot(magiminCounts(b = 6)),
    SackOfSlime(magiminCounts(c = 6)),
    ;

    override val displayName = name.convertToTitleCase()
}
