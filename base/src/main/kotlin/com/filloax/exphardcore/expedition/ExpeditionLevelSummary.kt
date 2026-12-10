package com.filloax.exphardcore.expedition

import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.NbtIo
import net.minecraft.nbt.NbtOps
import net.minecraft.world.level.gamerules.GameRuleMap
import java.nio.file.Files
import java.nio.file.Path

// Helper interface to allow world select to show Expedition
interface ExpeditionLevelSummary {
    var exphardcore_isExpedition: Boolean

    companion object {
        // Read gamerule directly as summary does not store them
        @JvmStatic
        fun readExpeditionRule(levelDir: Path): Boolean {
            val file = levelDir.resolve("data").resolve("minecraft").resolve("game_rules.dat")
            if (!Files.isRegularFile(file)) return false
            return try {
                val tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap())
                GameRuleMap.TYPE.codec()
                    .parse(NbtOps.INSTANCE, tag.getCompoundOrEmpty("data"))
                    .result()
                    .map { it.get(ExpeditionGameRules.EXPEDITION) ?: false }
                    .orElse(false)
            } catch (e: Exception) {
                false
            }
        }
    }
}
