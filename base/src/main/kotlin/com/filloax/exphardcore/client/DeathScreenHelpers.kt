package com.filloax.exphardcore.client

import com.filloax.exphardcore.config.exphardcoreConfig
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

object DeathScreenHelpers {
    @JvmStatic
    fun getCustomDeathScreenRespawnText(original: MutableComponent): MutableComponent {
        return if (clientExpeditionMode && exphardcoreConfig.replaceDeathScreenRespawnText) {
            Component.translatable("exphardcore.deathScreen.respawn")
        } else {
            original
        }
    }
}