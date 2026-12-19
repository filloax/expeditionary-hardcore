package com.filloax.exphardcore.client

import com.filloax.exphardcore.character.PlayerLifeData

data class ClientPlayerData(
    val lifeData: PlayerLifeData,
    val isLastLife: Boolean,
)

var clientPlayerData: ClientPlayerData? = null

// Whether the currently connected world is in the mod's gamemode
var clientExpeditionMode: Boolean = false
