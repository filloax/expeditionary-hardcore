package com.filloax.exphardcore.character

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.PERSISTENT_DATA_PLAYER_LIVES
import com.filloax.exphardcore.character.LifeHandler.isLastExpeditionLife
import com.filloax.exphardcore.character.quirk.LifeQuirkClientInfo
import com.filloax.exphardcore.network.ClientboundLifeSyncPacket
import com.filloax.fxlib.api.codec.codec
import com.filloax.fxlib.api.json.BlockPosSerializer
import com.filloax.fxlib.api.json.UUIDSerializer
import com.filloax.fxlib.api.networking.sendPacket
import com.filloax.fxlib.api.savedata.FxSavedData
import com.filloax.exphardcore.utils.id
import com.filloax.exphardcore.utils.randomFor
import com.filloax.fxlib.api.json.IdentifierSerializer
import com.filloax.fxlib.api.json.IntToBooleanSerializer
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.random.Random
import net.minecraft.core.BlockPos
import net.minecraft.core.UUIDUtil
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.*

fun ServerPlayer.getExpeditionLife() = PlayerLifeData.getCurrentForPlayer(this)
fun ServerPlayer.getExpeditionLifeOrNull() = PlayerLifeData.getCurrentForPlayerOrNull(this)
fun ServerPlayer.newExpeditionLife() = PlayerLifeData.createNewForPlayer(this)
fun ServerPlayer.getAllExpeditionLives() = PlayerLifeData.getAllLives(this)

// Call whenever PlayerLifeData changes server-side, so the client never has to ask on demand
fun ServerPlayer.syncExpeditionLife() {
    val life = getExpeditionLifeOrNull()
    val isLastLife = isLastExpeditionLife()
    // TODO max lives
    sendPacket(ClientboundLifeSyncPacket(life, isLastLife = isLastLife))
}

/**
 * Per the mod's concept, every new "life" (respawn) is a
 * new character, with things like name, quirks, Figura/other model,
 * etc. configurable.
 */
// Do not use boolean for fields due to how serializer.codec() works
@Serializable
data class PlayerLifeData(
    @Serializable(with=UUIDSerializer::class)
    val id: UUID,
    @Serializable(with = IntToBooleanSerializer::class)
    var didCreation: Boolean = false,
    var name: String? = null,
    @Serializable(with=BlockPosSerializer::class)
    var spawnPoint: BlockPos,
    @Serializable(with= IdentifierSerializer::class)
    val modelId: Identifier,
    var quirk: LifeQuirkClientInfo? = null,
    @Serializable(with=BlockPosSerializer::class)
    var deathPoint: BlockPos? = null,
    @Serializable(with = IdentifierSerializer::class)
    var loadoutId: Identifier? = null,
    var spawnGameTime: Long? = null,
    var spawnRealTime: Long? = null,
    var deathGameTime: Long? = null,
    var deathRealTime: Long? = null,
) {
    @Transient
    lateinit var server: MinecraftServer

    val model: PlayerModelDefinition?
        get() {
            if (!PlayerModelResolver.playerModelsByKey.containsKey(modelId))
                ExpeditionaryHardcore.LOGGER.warn("Player model {} not found, using default", modelId)
            return PlayerModelResolver.playerModelsByKey[modelId]
        }

    fun setDirty() {
        val data = ServerAllPlayersLifeData.get(server)
        data.setDirty()
    }

    fun random(salt: Long = 0): Random = randomFor(id, salt)

    companion object {
        fun getCurrentForPlayer(player: ServerPlayer): PlayerLifeData {
            val data = ServerAllPlayersLifeData.get(player.level().server)
            val allLives = data.playerData.getOrPut(player.uuid) { mutableListOf() }
            if (allLives.isEmpty()) {
                allLives.add(createNewForPlayer(player))
                data.setDirty()
            }
            return allLives.last().also { finalize(it, player.level().server) }
        }

        fun getCurrentForPlayerOrNull(player: ServerPlayer): PlayerLifeData? {
            val data = ServerAllPlayersLifeData.get(player.level().server)
            val allLives = data.playerData.getOrPut(player.uuid) { mutableListOf() }
            return allLives.lastOrNull()?.also { finalize(it, player.level().server) }
        }

        fun createNewForPlayer(player: ServerPlayer): PlayerLifeData {
            val data = ServerAllPlayersLifeData.get(player.level().server)
            val allLives = data.playerData.getOrPut(player.uuid) { mutableListOf() }
            val newId = UUID.randomUUID()
            val random = randomFor(newId)

            val model = selectCyclingNewElements(allLives.map { it.modelId }, PlayerModelResolver.playerModelsByKey.keys)
                .sortedBy { it.toString() }
                .random(random)

            return PlayerLifeData(
                newId,
                false,
                null,
                player.blockPosition(),
                model,
                spawnGameTime = player.level().server.overworld().gameTime,
                spawnRealTime = System.currentTimeMillis(),
            ).also {
                finalize(it, player.level().server)
                allLives.add(it)
                data.setDirty()
            }
        }

        fun getAllLives(player: ServerPlayer) = ServerAllPlayersLifeData.get(player.level().server)
            .playerData[player.uuid]
            ?.map { finalize(it, player.level().server) }
            ?: emptyList()

        private fun finalize(data: PlayerLifeData, server: MinecraftServer): PlayerLifeData {
            data.server = server
            return data
        }

    }
}

class ServerAllPlayersLifeData private constructor(
    playerData: Map<UUID, List<PlayerLifeData>> = mapOf(),
    // Use to track save file passing, offline mode, etc.
    var lastSingleplayerOwner: UUID? = null,
) : FxSavedData<ServerAllPlayersLifeData>(CODEC) {
    val playerData = playerData.mapValues { (id, ls) -> ls.toMutableList() }.toMutableMap()

    companion object {
        val CODEC: Codec<ServerAllPlayersLifeData> = RecordCodecBuilder.create { builder -> builder.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, PlayerLifeData.serializer().codec().listOf())
                    .optionalFieldOf("playerData", mapOf()).forGetter(ServerAllPlayersLifeData::playerData),
            UUIDUtil.STRING_CODEC.optionalFieldOf("lastSingleplayerOwner")
                    .forGetter { Optional.ofNullable(it.lastSingleplayerOwner) },
        ).apply(builder) { data, owner -> ServerAllPlayersLifeData(data, owner.orElse(null)) } }

        private val DEF = define(id(PERSISTENT_DATA_PLAYER_LIVES), ::ServerAllPlayersLifeData, CODEC)

        internal fun get(server: MinecraftServer): ServerAllPlayersLifeData {
            return server.loadData(DEF)
        }
    }
}