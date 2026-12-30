package com.vortex.mmorpg

/**
 * v9.70: forge artifacts (Veyra rulebook shard layer).
 * A raw shard forges only a matching-affinity artifact; an Unbound
 * shard matches everything and can stand in for any affinity.
 * Each affinity has one named artifact weapon and one named
 * artifact armor. Forging costs [SHARD_COST] matching shards
 * (Unbound shards may fill the cost) plus [COIN_COST] coins.
 * You may own many artifacts but attune only one artifact weapon
 * and one artifact armor at a time; the attuned artifact's effect
 * is the affinity's infusion effect at double strength, and it
 * stacks with a normal shard infusion.
 */
object Artifacts970 {
    const val SHARD_COST = 3
    const val COIN_COST = 1500   // v10.29 (was 1000)
    const val POWER = 2   // effect strength vs a plain infusion

    data class Artifact(val affinity: String, val weaponName: String, val armorName: String)

    /** One weapon + one armor per affinity, in Shards925.AFFINITIES order. */
    val ARTIFACTS = listOf(
        Artifact("Ember", "Pyreheart, Blade of the First Ember", "Cinderveil Aegis"),
        Artifact("Frost", "Rimefang, the Winter's Tooth", "Glacierheart Aegis"),
        Artifact("Storm", "Stormlash, the Sky's Verdict", "Tempestmantle Aegis"),
        Artifact("Venom", "Mirefang, the Widow's Kiss", "Venomweave Aegis"),
        Artifact("Radiant", "Lanternbrand, Dawn of the Hull", "Dawnward Aegis"),
        Artifact("Force", "Starfall Maul, the Crater's Answer", "Star-Iron Aegis"),
        Artifact("Void", "Voidmaw, the Unmaking", "Eventide Aegis"),
        Artifact("Thunder", "Thunderclap, Voice of the Scar", "Pealward Aegis"),
        Artifact("Necrotic", "Gravewhisper, the Last Tithe", "Tombveil Aegis"),
        Artifact("Psychic", "Mindreaver, the Dream Eater", "Dreamward Aegis"),
        Artifact("Shadow", "Nightfang, the Unseen Edge", "Umbral Aegis"),
        Artifact("Time", "Hourglass Edge, the Borrowed Second", "Chronoward Aegis"),
        Artifact("Blood", "Bloodletter, the Covenant's Price", "Crimson Aegis"),
        Artifact("Glass", "Gallowglass, the Shattering", "Mirrorheart Aegis"),
        Artifact("Ash", "Ashcaller, the Twice-Burned", "Ashen Aegis"),
        Artifact("Tide", "Tidecaller, the Drowning Bell", "Deepwater Aegis"),
        Artifact("Thorn", "Briarheart, the Rooted Blade", "Briarwall Aegis"),
        Artifact("Oath", "Oathkeeper, the Sworn Edge", "Oathbound Aegis"),
        Artifact("Luck", "Fate's Coin, the Gambler's Edge", "Fortune's Aegis"),
        Artifact("Unbound", "The Unbound Star, Blade Without a Master", "Aegis of the Fallen Star")
    )

    fun byAffinity(name: String): Artifact? = ARTIFACTS.firstOrNull { it.affinity == name }

    /** Owned-set key: "W:Ember" / "A:Ember". */
    fun key(affinity: String, armor: Boolean) = (if (armor) "A:" else "W:") + affinity

    fun nameOf(affinity: String, armor: Boolean): String {
        val a = byAffinity(affinity) ?: return affinity + " Artifact"
        return if (armor) a.armorName else a.weaponName
    }
}
