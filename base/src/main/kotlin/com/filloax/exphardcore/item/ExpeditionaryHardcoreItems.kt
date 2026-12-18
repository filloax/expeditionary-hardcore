package com.filloax.exphardcore.item

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.utils.id
import com.filloax.fxlib.api.registration.registryDelegate
import net.minecraft.core.HolderSet
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.item.*
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.DamageResistant
import net.minecraft.world.item.component.WritableBookContent
import net.minecraft.world.item.component.WrittenBookContent

object ExpeditionaryHardcoreItems {
	val all = mutableMapOf<Identifier, Item>()
	private val allInitializers = mutableMapOf<Identifier, () -> Item>()

	val EXPEDITIONERS_LOGBOOK by make("expeditioner_logbook") { props ->
		ExpeditionersLogbookItem(
			props
				.component(DataComponents.WRITABLE_BOOK_CONTENT, WritableBookContent.EMPTY)
				.rarity(Rarity.UNCOMMON)
				.stacksTo(1)
				.fireAndExplosionResistant()
		)
	}

	val SIGNED_EXPEDITIONERS_LOGBOOK by make("signed_expeditioner_logbook") { props ->
		SignedExpeditionersLogbookItem(
			props
				.component(DataComponents.WRITTEN_BOOK_CONTENT, WrittenBookContent.EMPTY)
				.rarity(Rarity.UNCOMMON)
				.stacksTo(1)
				.fireAndExplosionResistant()
		)
	}

	val DISC_SONO_ANCORA_VIVA by makeDisc(
		"disc_sono_ancora_viva",
		ExpeditionaryHardcoreJukeboxSongs.SONO_ANCORA_VIVA
	)

	val DISCS_ORDERED: List<Item> by lazy {
		if (!ExpeditionaryHardcore.cydoniaMode) listOf(
			DISC_SONO_ANCORA_VIVA,
		)
		else emptyList()
	}

	private fun Properties.fireAndExplosionResistant(): Properties = delayedComponent(DataComponents.DAMAGE_RESISTANT) { context ->
		val resistantTo = (context.getOrThrow(DamageTypeTags.IS_FIRE).toList()
			+ context.getOrThrow(DamageTypeTags.IS_EXPLOSION).toList())
		DamageResistant(HolderSet.direct(resistantTo))
	}

	// supplier gets a Properties with the registry id already set, since Item's
	// constructor requires it (throws "Item id not set" otherwise)
	private inline fun <reified T : Item> make(name: String, enabled: Boolean = true, noinline supplier: (Properties) -> T) = registryDelegate(
		id(name)
	) {
		if (!enabled && !ExpeditionaryHardcore.isDatagen) return@registryDelegate
		if (allInitializers.containsKey(id)) {
			throw IllegalArgumentException("Item $id already registered!")
		}

		allInitializers[id] = {
			val item = supplier(defaultBuilder(name))
			all[id] = item
			init(item)
			item
		}
	}

	// discs (and their assets) are not included in cydonia mode
	private fun makeDisc(
		name: String, jukeboxSong: ResourceKey<JukeboxSong>,
		properties: Properties.() -> Properties = { this },
	) = make(name, !ExpeditionaryHardcore.cydoniaMode) { props ->
		Item(
			props.properties().stacksTo(1).jukeboxPlayable(jukeboxSong),
		)
	}

	fun registerItems(registrator: (Identifier, Item) -> Unit) {
		allInitializers.forEach{
			registrator(it.key, it.value())
		}
	}

	private fun defaultBuilder(name: String) = Properties().setId(ResourceKey.create(Registries.ITEM, id(name)))
}