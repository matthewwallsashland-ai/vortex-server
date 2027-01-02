package com.vortex.mmorpg

/** v10.16: achievements, guilds, gathering nodes and resource crafting.
 *  Pure definitions; GameView owns state, drawing and rewards. */
object Legacy1016 {
    // Resources gathered from world nodes.
    val RES_NAMES = arrayOf("Timber", "Star Ore", "Moon Herb", "Shard Crystal")
    val RES_GLYPHS = arrayOf("🪵", "⛏", "🌿", "💎")
    val RES_COLORS = intArrayOf(
        (0xFF shl 24) or 0xB07A3F, (0xFF shl 24) or 0xB8C4D8,
        (0xFF shl 24) or 0x4ADE80, (0xFF shl 24) or 0xC07BFF)
    const val NODE_COUNT = 12
    const val NODE_RESPAWN = 45f
    const val GATHER_SECONDS = 3f   // v10.18: stand at the node this long to gather

    class Guild(val name: String, val glyph: String, val color: Int, val perk: String)
    val GUILDS = arrayOf(
        Guild("Lanternbearers", "🏮", (0xFF shl 24) or 0xFFD76A, "+1 gather yield per 5 guild levels"),
        Guild("Hullguard", "🛡", (0xFF shl 24) or 0x7EA8FF, "Crafting can yield a bonus copy"),
        Guild("Shardrunners", "◆", (0xFF shl 24) or 0x3ED6B8, "+1% XP per guild level"),
        Guild("Hollowcallers", "☠", (0xFF shl 24) or 0xC07BFF, "+2% achievement coins per guild level")
    )
    /** Guild level 1..20 from guild XP. */
    fun guildLevel(xp: Int): Int {
        var lv = 1
        while (lv < 20 && xp >= lv * lv * 100) lv++
        return lv
    }
    fun guildXpForNext(lv: Int): Int = if (lv >= 20) 0 else lv * lv * 100

    // metric: 0 kills, 1 bosses, 2 dungeon chests, 3 gathers, 4 crafts,
    // 5 hero level, 6 guild level, 7 vault items, 8 achievements claimed
    class Ach(val id: String, val title: String, val desc: String, val metric: Int,
              val target: Int, val coins: Int, val xp: Int, val glyph: String)
    val ACHIEVEMENTS = arrayOf(
        Ach("k100", "First Blood", "Slay 100 monsters", 0, 100, 200, 300, "⚔"),
        Ach("k1000", "Monster Hunter", "Slay 1,000 monsters", 0, 1000, 1500, 2500, "⚔"),
        Ach("k10000", "Scourge of the Scar", "Slay 10,000 monsters", 0, 10000, 12000, 20000, "☠"),
        Ach("b10", "Boss Breaker", "Defeat 10 bosses", 1, 10, 500, 800, "👑"),
        Ach("b100", "Kingslayer", "Defeat 100 bosses", 1, 100, 6000, 10000, "👑"),
        Ach("d1", "Into the Dark", "Open a dungeon chest", 2, 1, 300, 400, "🕳"),
        Ach("d25", "Delver", "Open 25 dungeon chests", 2, 25, 4000, 6000, "🕳"),
        Ach("g50", "Gatherer", "Gather 50 resource nodes", 3, 50, 400, 500, "🌿"),
        Ach("g500", "Master Gatherer", "Gather 500 resource nodes", 3, 500, 5000, 7000, "⛏"),
        Ach("c10", "Artisan", "Craft 10 items", 4, 10, 400, 500, "⚒"),
        Ach("c100", "Master Artisan", "Craft 100 items", 4, 100, 5000, 7000, "⚒"),
        Ach("l10", "Seasoned", "Reach hero level 10", 5, 10, 500, 0, "✦"),
        Ach("l25", "Veteran", "Reach hero level 25", 5, 25, 2500, 0, "✦"),
        Ach("l50", "Legend", "Reach hero level 50", 5, 50, 10000, 0, "★"),
        Ach("l100", "Living Myth", "Reach hero level 100", 5, 100, 40000, 0, "★"),
        Ach("gu5", "Guildmate", "Reach guild level 5", 6, 5, 800, 1000, "🏮"),
        Ach("gu15", "Guild Champion", "Reach guild level 15", 6, 15, 8000, 12000, "🏮"),
        Ach("v50", "Hoarder", "Store 50 items in the vault", 7, 50, 1000, 1000, "🏛"),
        Ach("v150", "Dragon's Hoard", "Fill the 100-slot vault", 7, 100, 8000, 8000, "🏛")   // v10.17
    )

    // output: 0 potion heal, 1 potion might, 2 scroll, 3 shard dust,
    // 4 essence, 5 lantern draught, 6 coins (sell crafted goods),
    // 7 potion swift, 8 potion stone, 9 rune dust, 10 random rune,
    // 11 raw shard, 12 forge weapon (amount = Craft976 grade),
    // 13 forge armor (amount = Craft976 grade), 14 hero XP
    class Recipe(val name: String, val desc: String, val cost: IntArray,
                 val output: Int, val amount: Int, val glyph: String)
    val RECIPES = arrayOf(
        Recipe("Healing Draught", "Craft a Lantern Healing Draught", intArrayOf(0, 0, 3, 0), 0, 1, "🧪"),
        Recipe("Might Draught", "Craft a Might potion", intArrayOf(2, 0, 2, 0), 1, 1, "💪"),
        Recipe("Enchantment Scroll", "Craft a random rank I scroll", intArrayOf(0, 2, 0, 1), 2, 1, "📜"),
        Recipe("Greater Scroll", "Craft a random rank II scroll", intArrayOf(0, 4, 2, 3), 2, 2, "📜"),
        Recipe("Shard Dust", "Refine crystal into 10 Shard Dust", intArrayOf(0, 3, 0, 2), 3, 10, "✧"),
        Recipe("Essence", "Distil herbs into 3 Essence", intArrayOf(0, 0, 5, 1), 4, 3, "🔮"),
        Recipe("Lantern Draught", "Cleanse Corruption when drunk", intArrayOf(2, 0, 4, 2), 5, 1, "🏮"),
        Recipe("Trade Goods", "Sell crafted goods for 150 coins", intArrayOf(4, 4, 0, 0), 6, 150, "●"),   // v10.29 (was 250)
        // v10.19: more resource recipes, forge crafting included.
        Recipe("Swift Draught", "Craft a Draught of Tide Swiftness", intArrayOf(0, 0, 3, 1), 7, 1, "💨"),
        Recipe("Stone Draught", "Craft a Draught of Star-Iron Skin", intArrayOf(2, 3, 0, 0), 8, 1, "🛡"),
        Recipe("Supreme Scroll", "Craft a random rank III scroll", intArrayOf(0, 8, 6, 7), 2, 3, "📜"),
        // v10.21: enchantment scrolls up to God rank, steep gathered prices.
        Recipe("Mythic Scroll", "Craft a random rank IV Mythic scroll", intArrayOf(6, 16, 12, 14), 2, 4, "📜"),
        Recipe("Super Rare Scroll", "Craft a random rank V Super Rare scroll", intArrayOf(10, 28, 20, 26), 2, 5, "📜"),
        Recipe("Mega Rare Scroll", "Craft a random rank VI Mega Rare scroll", intArrayOf(16, 44, 32, 42), 2, 6, "📜"),
        Recipe("God Scroll", "Craft a random rank VII God scroll", intArrayOf(26, 72, 52, 70), 2, 7, "📜"),
        Recipe("Rune Dust", "Grind crystal into 40 Rune Dust for the Rune Forge", intArrayOf(0, 2, 0, 3), 9, 40, "✦"),   // v10.29 (was 25)
        Recipe("Greater Essence", "Distil a rich batch of 8 Essence", intArrayOf(3, 0, 10, 4), 4, 8, "🔮"),
        Recipe("Forged Rune", "Forge a random rune at your level", intArrayOf(0, 8, 4, 8), 10, 1, "◎"),
        Recipe("Raw Shard", "Grow a raw shard, random affinity (+1 Corruption)", intArrayOf(0, 6, 6, 12), 11, 1, "◆"),
        Recipe("Forge Weapon", "Forge a random Fine weapon (Uncommon-Legendary)", intArrayOf(8, 10, 2, 4), 12, 1, "⚔"),
        Recipe("Forge Armor", "Forge random Fine armor (Uncommon-Legendary)", intArrayOf(10, 8, 4, 2), 13, 1, "🛡"),
        Recipe("Masterwork Weapon", "Forge a random Masterwork weapon (Rare-Legendary)", intArrayOf(16, 22, 8, 12), 12, 2, "⚔"),
        Recipe("Masterwork Armor", "Forge random Masterwork armor (Rare-Legendary)", intArrayOf(22, 16, 12, 8), 13, 2, "🛡"),
        // v10.20: the forge ladder above Masterwork — Mythic, Super Rare,
        // Mega Rare and God weapons at steep gathered-resource prices.
        Recipe("Mythic Weapon", "Forge a weapon (Epic-Mythic, Mythic 25%)", intArrayOf(30, 40, 16, 24), 12, 3, "⚔"),
        Recipe("Super Rare Weapon", "Forge a weapon (Legendary-Super Rare, Super 20%)", intArrayOf(50, 70, 28, 44), 12, 4, "⚔"),
        Recipe("Mega Rare Weapon", "Forge a weapon (Mythic-Mega Rare, Mega 20%)", intArrayOf(80, 110, 44, 70), 12, 5, "⚔"),
        Recipe("God Weapon", "Forge a weapon (Super Rare-God, God 25%)", intArrayOf(130, 180, 70, 120), 12, 6, "⚔"),
        Recipe("Mythic Armor", "Forge armor (Epic-Mythic, Mythic 25%)", intArrayOf(40, 30, 24, 16), 13, 3, "🛡"),
        Recipe("Super Rare Armor", "Forge armor (Legendary-Super Rare, Super 20%)", intArrayOf(70, 50, 44, 28), 13, 4, "🛡"),
        Recipe("Mega Rare Armor", "Forge armor (Mythic-Mega Rare, Mega 20%)", intArrayOf(110, 80, 70, 44), 13, 5, "🛡"),
        Recipe("God Armor", "Forge armor (Super Rare-God, God 25%)", intArrayOf(180, 130, 120, 70), 13, 6, "🛡"),
        Recipe("Hero Feast", "Cook gathered fare for 1,000 hero XP", intArrayOf(4, 0, 6, 2), 14, 1000, "🍖"),
        Recipe("Grand Trade Goods", "Sell grand crafted goods for 600 coins", intArrayOf(14, 14, 6, 6), 6, 600, "●")   // v10.29 (was 900)
    )
}
