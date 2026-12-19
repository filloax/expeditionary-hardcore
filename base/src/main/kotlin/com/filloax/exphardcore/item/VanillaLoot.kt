package com.filloax.exphardcore.item

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.config.exphardcoreConfig
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.storage.loot.BuiltInLootTables
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition

object VanillaLoot {
    // Roughly match 13/cat chances
    private val DISC_CHEST_CHANCES: Map<ResourceKey<LootTable>, Float> = mapOf(
        BuiltInLootTables.SIMPLE_DUNGEON to 0.19f,
        BuiltInLootTables.WOODLAND_MANSION to 0.25f,
        BuiltInLootTables.ANCIENT_CITY to 0.16f,
    )

    fun extraPool(table: ResourceKey<LootTable>): LootPool.Builder? {
        if (ExpeditionaryHardcore.cydoniaMode) return null
        if (!exphardcoreConfig.addMusicDiscsToLoot) return null

        val discs = ExpeditionaryHardcoreItems.DISCS_ORDERED
        if (discs.isEmpty()) return null
        val chance = DISC_CHEST_CHANCES[table] ?: return null

        val pool = LootPool.lootPool().`when`(LootItemRandomChanceCondition.randomChance(chance))
        discs.forEach { pool.add(LootItem.lootTableItem(it)) }
        return pool
    }
}
