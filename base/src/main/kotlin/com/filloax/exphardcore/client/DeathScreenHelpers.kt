package com.filloax.exphardcore.client

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.config.exphardcoreConfig
import net.minecraft.SharedConstants
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import java.util.function.Consumer

object DeathScreenHelpers {
    @JvmStatic
    fun getCustomDeathScreenRespawnText(original: MutableComponent): MutableComponent {
        return if (clientExpeditionMode && exphardcoreConfig.replaceDeathScreenRespawnText) {
            Component.translatable("exphardcore.deathScreen.respawn")
        } else {
            original
        }
    }

    @JvmStatic
    fun addDeathScreenText(consumer: Consumer<MutableComponent>) {
        if (clientExpeditionMode && exphardcoreConfig.statsOnDeathScreen) {
            val life = clientPlayerData?.lifeData ?: return
            val spawnTime = life.spawnGameTime ?: return
            val endTime = life.deathGameTime ?: Minecraft.getInstance().level?.gameTime ?: return
            val ticks = (endTime - spawnTime).coerceAtLeast(0)
            val days = ticks / SharedConstants.TICKS_PER_GAME_DAY
            val text = if (days >= 1) {
                Component.translatable("exphardcore.deathScreen.lifeDuration.days", days)
            } else {
                val hours = ticks / (SharedConstants.TICKS_PER_GAME_DAY / 24)
                Component.translatable("exphardcore.deathScreen.lifeDuration.hours", hours)
            }
            consumer.accept(text)
        }
    }

    @JvmStatic
    fun hasFinishedLives(): Boolean {
        return clientExpeditionMode && clientPlayerData?.isLastLife == true
    }

    @JvmStatic
    fun shouldDisableSpectate(): Boolean {
        return ExpeditionaryHardcore.cydoniaMode && hasFinishedLives()
    }
}
