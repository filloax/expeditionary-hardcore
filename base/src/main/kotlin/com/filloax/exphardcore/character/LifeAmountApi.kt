package com.filloax.exphardcore.character

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.expedition.ExpeditionMode
import com.filloax.exphardcore.utils.id
import com.ruslan.apibalego.api.Apibalego
import com.ruslan.apibalego.http.ApiEntry
import com.ruslan.apibalego.http.ApiEntryHandler
import kotlinx.serialization.Serializable
import net.minecraft.server.MinecraftServer

/**
Do not reference if Apibalego is not loaded
 */
object LifeAmountApibalego: ApiEntryHandler<LifeAmountApibalego.LifeAmountApibalegoConfig> {
    var overrideMaxLives: Int? = null
        private set
    var overrideIsLastLife: Boolean? = null
        private set

    fun init() {
        Apibalego.registerApiHandler(id("max_lives"), LifeAmountApibalegoConfig.serializer(), this)
    }

    override fun handleApiUpdate(
        server: MinecraftServer,
        entries: Collection<ApiEntry<LifeAmountApibalegoConfig>>
    ) {
        if (entries.isEmpty()) return
        if (entries.size > 1) {
            ExpeditionaryHardcore.LOGGER.warn("Received multiple max lives config entries! Using last")
        }
        val lastEntry = entries.last()

        val newMaxLives = lastEntry.details!!.overrideMaxLives
        val newIsLastLife = lastEntry.details!!.overrideIsLastLife

        // Apibalego dispatches from its http thread
        server.execute {
            if (newMaxLives == overrideMaxLives && newIsLastLife == overrideIsLastLife) return@execute

            overrideMaxLives = newMaxLives
            overrideIsLastLife = newIsLastLife

            ExpeditionaryHardcore.LOGGER.info("Max lives override updated: {} lives, is last life: {}", newMaxLives, newIsLastLife)

            if (ExpeditionMode.enabled) {
                server.playerList.players.forEach { it.syncExpeditionLife() }
            }
        }
    }

    @Serializable
    data class LifeAmountApibalegoConfig(
        val overrideMaxLives: Int? = null,
        val overrideIsLastLife: Boolean? = null,
    ) {}
}
