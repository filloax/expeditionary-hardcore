package com.filloax.exphardcore.sound

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.utils.id
import com.filloax.fxlib.api.registration.RegistryHolderDelegate
import net.minecraft.core.Holder
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvent

object ExpeditionaryHardcoreSounds {
    val all = mutableMapOf<Identifier, RegistryHolderDelegate<SoundEvent>>()

    val DISC_SONO_ANCORA_VIVA by make("disc_sono_ancora_viva", !ExpeditionaryHardcore.cydoniaMode)

    private fun make(name: String, enabled: Boolean = true) = RegistryHolderDelegate(id(name), SoundEvent.createVariableRangeEvent(id(name))).apply {
        if (!enabled && !ExpeditionaryHardcore.isDatagen) return@apply
        if (all.containsKey(id))
            throw IllegalArgumentException("Sound event $name already registered!")
        all[id] = this
    }

    fun registerSoundEvents(registrator: (Identifier, SoundEvent) -> Holder<SoundEvent>) {
        all.values.forEach {
            it.initHolder(registrator(it.id, it.value))
        }
    }
}
