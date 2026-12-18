package com.filloax.exphardcore.item

import com.filloax.exphardcore.sound.ExpeditionaryHardcoreSounds
import com.filloax.exphardcore.utils.id
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Util
import net.minecraft.world.item.JukeboxSong

object ExpeditionaryHardcoreJukeboxSongs {
    val SONO_ANCORA_VIVA = create("sono_ancora_viva")

    fun bootstrap(ctx: BootstrapContext<JukeboxSong>) {
        register(ctx, SONO_ANCORA_VIVA, ExpeditionaryHardcoreSounds.DISC_SONO_ANCORA_VIVA, 116)
    }

    private fun create(id: String) = ResourceKey.create(Registries.JUKEBOX_SONG, id(id))

    private fun register(
        context: BootstrapContext<JukeboxSong>,
        key: ResourceKey<JukeboxSong>,
        soundEvent: Holder<SoundEvent>,
        lengthInSeconds: Int,
        comparatorOutput: Int = 7
    ) {
        context.register(
            key, JukeboxSong(
                soundEvent, Component.translatable(Util.makeDescriptionId("jukebox_song", key.identifier())),
                lengthInSeconds.toFloat(), comparatorOutput
            )
        )
    }
}