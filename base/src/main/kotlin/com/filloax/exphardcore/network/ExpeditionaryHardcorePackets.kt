package com.filloax.exphardcore.network

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.character.CharacterCreationData
import com.filloax.exphardcore.character.LifeHandler.createExpeditionCharacter
import com.filloax.exphardcore.character.PlayerLifeData
import com.filloax.exphardcore.client.clientExpeditionMode
import com.filloax.exphardcore.client.ClientPlayerData
import com.filloax.exphardcore.client.clientPlayerData
import com.filloax.exphardcore.client.compat.DistantHorizonsCompat
import com.filloax.exphardcore.utils.id
import com.filloax.fxlib.api.FxLibServices
import com.filloax.fxlib.api.codec.streamCodec
import com.filloax.fxlib.api.networking.ToClientContext
import com.filloax.fxlib.api.networking.ToServerContext
import com.filloax.fxlib.api.networking.playC2S
import com.filloax.fxlib.api.networking.playS2C
import com.filloax.fxlib.api.optional
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec
import net.minecraft.sounds.SoundEvents
import kotlin.jvm.optionals.getOrNull

private typealias RStreamCodec<T> = StreamCodec<RegistryFriendlyByteBuf, T>

object ExpeditionaryHardcorePackets {
    object Types {
        val CHARACTER_CREATION = id("character_creation")
        val LIFE_SYNC = id("life_sync")
        val FORCE_AMBIENT_SOUND = id("force_ambient_sound")
        val EXPEDITION_SYNC = id("expedition_sync")
        val RESPAWNED_NEW_LIFE = id("respawned_new_life")
    }

    val CHARACTER_CREATION = ServerboundCharacterCreationPacket.ENTRY
    val LIFE_SYNC = ClientboundLifeSyncPacket.ENTRY
    val FORCE_AMBIENT_SOUND = AmbientSoundsPacket.ENTRY
    val EXPEDITION_SYNC = ClientboundExpeditionSyncPacket.ENTRY
    val RESPAWNED_NEW_LIFE = ClientboundRespawnedNewLifePacket.ENTRY


    fun registerPacketsC2S() {
        FxLibServices.networking.packetRegistrator.apply {
            playC2S(CHARACTER_CREATION, ServerPacketHandlers::handleCharacterCreation)
        }
    }

    fun registerPacketsS2C() {
        FxLibServices.networking.packetRegistrator.apply {
            playS2C(LIFE_SYNC, ClientPacketHandlers::handleLifeSync)
            playS2C(FORCE_AMBIENT_SOUND, ClientPacketHandlers::handleAmbientSounds)
            playS2C(EXPEDITION_SYNC, ClientPacketHandlers::handleExpeditionSync)
            playS2C(RESPAWNED_NEW_LIFE, ClientPacketHandlers::handleRespawnedNewLife)
        }
        registerAllTrackedData()
    }
}

class ServerboundCharacterCreationPacket(
    override val name: String,
) : CustomPacketPayload, CharacterCreationData {
    companion object {
        val CODEC: RStreamCodec<ServerboundCharacterCreationPacket> = ByteBufCodecs.stringUtf8(32)
            .cast<RegistryFriendlyByteBuf>()
            .map(::ServerboundCharacterCreationPacket, ServerboundCharacterCreationPacket::name)

        val TYPE = CustomPacketPayload.Type<ServerboundCharacterCreationPacket>(ExpeditionaryHardcorePackets.Types.CHARACTER_CREATION)
        val ENTRY = TypeAndCodec(TYPE, CODEC)
    }

    override fun type() = TYPE
}

private object ServerPacketHandlers {
    fun handleCharacterCreation(packet: ServerboundCharacterCreationPacket, context: ToServerContext) {
        val player = context.player
        player.createExpeditionCharacter(packet)
    }
}

class ClientboundLifeSyncPacket(
    val lifeData: PlayerLifeData?,
    val isLastLife: Boolean,
) : CustomPacketPayload {
    companion object {
        val CODEC: RStreamCodec<ClientboundLifeSyncPacket> = StreamCodec.composite(
            ByteBufCodecs.optional(PlayerLifeData.serializer().streamCodec()), ClientboundLifeSyncPacket::lifeData.optional(),
            ByteBufCodecs.BOOL, ClientboundLifeSyncPacket::isLastLife,
        ) { lifeData, isLastLife -> ClientboundLifeSyncPacket(lifeData.getOrNull(), isLastLife) }

        val TYPE = CustomPacketPayload.Type<ClientboundLifeSyncPacket>(ExpeditionaryHardcorePackets.Types.LIFE_SYNC)
        val ENTRY = TypeAndCodec(TYPE, CODEC)
    }

    override fun type() = TYPE
}

class ClientboundExpeditionSyncPacket(
    val enabled: Boolean,
) : CustomPacketPayload {
    companion object {
        val CODEC: RStreamCodec<ClientboundExpeditionSyncPacket> = ByteBufCodecs.BOOL
            .cast<RegistryFriendlyByteBuf>()
            .map(::ClientboundExpeditionSyncPacket, ClientboundExpeditionSyncPacket::enabled)

        val TYPE = CustomPacketPayload.Type<ClientboundExpeditionSyncPacket>(ExpeditionaryHardcorePackets.Types.EXPEDITION_SYNC)
        val ENTRY = TypeAndCodec(TYPE, CODEC)
    }

    override fun type() = TYPE
}

private object ClientPacketHandlers {
    fun handleLifeSync(packet: ClientboundLifeSyncPacket, context: ToClientContext) {
        clientPlayerData = packet.lifeData?.let { ClientPlayerData(it, packet.isLastLife) }
    }

    fun handleExpeditionSync(packet: ClientboundExpeditionSyncPacket, context: ToClientContext) {
        clientExpeditionMode = packet.enabled
    }

    fun handleAmbientSounds(packet: AmbientSoundsPacket, context: ToClientContext) {
        context.client.submit {
            context.client.player?.let { player ->
                val simpleSoundInstance = SimpleSoundInstance.forAmbientMood(
                    SoundEvents.AMBIENT_CAVE.value(),
                    player.random,
                    player.x,
                    player.eyeY,
                    player.z
                )
                context.client.soundManager.play(simpleSoundInstance)
            }
        }
    }

    fun handleRespawnedNewLife(packet: ClientboundRespawnedNewLifePacket, context: ToClientContext) {
        context.client.submit {
            // trigger distant horizons temporary disabling to avoid spawning into LODs
            if (!packet.isFirstLife && ExpeditionaryHardcore.modCompat.isDistantHorizonsLoaded) {
                DistantHorizonsCompat.disableDistantHorizonsTemporarily()
            }
        }
    }
}

abstract class EmptyPacket : CustomPacketPayload {
    companion object {
        fun <T : EmptyPacket> codec(cons: () -> T): RStreamCodec<T> = StreamCodec.of({ _, _ ->}, { cons() })
    }
}

class AmbientSoundsPacket : EmptyPacket() {
    companion object {
        val TYPE = CustomPacketPayload.Type<AmbientSoundsPacket>(ExpeditionaryHardcorePackets.Types.FORCE_AMBIENT_SOUND)
        val CODEC = codec(::AmbientSoundsPacket)
        val ENTRY = TypeAndCodec(TYPE, CODEC)
    }

    override fun type() = TYPE
}

data class ClientboundRespawnedNewLifePacket(
    val isFirstLife: Boolean
): CustomPacketPayload {
    companion object {
        val CODEC: RStreamCodec<ClientboundRespawnedNewLifePacket> = ByteBufCodecs.BOOL
            .cast<RegistryFriendlyByteBuf>()
            .map(::ClientboundRespawnedNewLifePacket, ClientboundRespawnedNewLifePacket::isFirstLife)

        val TYPE = CustomPacketPayload.Type<ClientboundRespawnedNewLifePacket>(ExpeditionaryHardcorePackets.Types.RESPAWNED_NEW_LIFE)
        val ENTRY = TypeAndCodec(TYPE, CODEC)
    }

    override fun type() = TYPE
}