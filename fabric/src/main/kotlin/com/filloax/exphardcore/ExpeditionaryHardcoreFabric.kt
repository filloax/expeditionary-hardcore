package com.filloax.exphardcore

import com.filloax.exphardcore.client.model.PlayerModelOverrides
import com.filloax.exphardcore.item.ExpeditionaryHardcoreDataComponents
import com.filloax.exphardcore.item.ExpeditionaryHardcoreItems
import com.filloax.exphardcore.item.VanillaLoot
import com.filloax.exphardcore.character.PlayerModelDefinitions
import com.filloax.exphardcore.character.quirk.LifeQuirkDefinitions
import com.filloax.exphardcore.effect.ExpeditionaryHardcoreMobEffects
import com.filloax.exphardcore.expedition.ExpeditionGameRules
import com.filloax.exphardcore.sound.ExpeditionaryHardcoreSounds
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.fabricmc.fabric.api.loot.v3.LootTableEvents
import net.fabricmc.fabric.api.resource.v1.ResourceLoader
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackType
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Items

object ExpeditionaryHardcoreFabric : ModInitializer, ExpeditionaryHardcore() {
    override fun onInitialize() {
        initialize()
    }

    override fun initRegistries() {
        ExpeditionaryHardcoreItems.registerItems { id, value -> Registry.register(BuiltInRegistries.ITEM, id, value) }
        ExpeditionaryHardcoreDataComponents.registerDataComponents { id, value ->
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value)
        }
        ExpeditionaryHardcoreMobEffects.registerEffects { id, value ->
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id, value)
        }
        ExpeditionGameRules.register { id, rule -> Registry.register(BuiltInRegistries.GAME_RULE, id, rule) }
        ExpeditionaryHardcoreSounds.registerSoundEvents { id, value ->
            Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, value)
        }
    }

    override fun initItemGroups() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register {
                it.insertAfter(Items.WRITABLE_BOOK, ExpeditionaryHardcoreItems.EXPEDITIONERS_LOGBOOK)
                ExpeditionaryHardcoreItems.DISCS_ORDERED.reversed().forEach { disc ->
                    it.insertAfter(Items.MUSIC_DISC_BOUNCE, disc)
                }
            }
    }

    override fun registerLootModifications() {
        LootTableEvents.MODIFY.register { key, builder, source, _ ->
            if (!source.isBuiltin) return@register
            VanillaLoot.extraPool(key)?.let { builder.withPool(it) }
        }
    }

    override fun registerResourceListeners() {
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
            Identifier.fromNamespaceAndPath(MOD_ID, "player_model_definitions"),
            PlayerModelDefinitions.ReloadListener(),
        )
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
            Identifier.fromNamespaceAndPath(MOD_ID, "life_quirk_definitions"),
            LifeQuirkDefinitions.ReloadListener(),
        )
    }

    override fun registerClientResourceListeners() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            Identifier.fromNamespaceAndPath(MOD_ID, "player_models"),
            PlayerModelOverrides.reloadListener,
        )
    }
}
