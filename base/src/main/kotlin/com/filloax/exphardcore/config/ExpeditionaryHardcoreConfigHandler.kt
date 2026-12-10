package com.filloax.exphardcore.config

import com.filloax.exphardcore.ExpeditionaryHardcore
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder
import dev.isxander.yacl3.platform.YACLPlatform
import net.minecraft.resources.Identifier

/**
 * Wrap/contain config initialization to avoid changing the main mod file
 * if the library changes initialization means between versions.
 */
object ExpeditionaryHardcoreConfigHandler {
    val mainHandler: ConfigClassHandler<ExpeditionaryHardcoreConfig> by lazy {
        createHandler(ExpeditionaryHardcoreConfig::class.java, "config", ExpeditionaryHardcore.MOD_ID)
    }
    val cydoniaHandler: ConfigClassHandler<CydoniaModeConfig> by lazy {
        createHandler(CydoniaModeConfig::class.java, "cydonia_config", "${ExpeditionaryHardcore.MOD_ID}_cydonia")
    }

    var initialized = false
        private set

    fun initConfig() {
        val migrated = ConfigMigrations.migrateAll(YACLPlatform.getConfigDir())

        ExpeditionaryHardcoreConfig.setSource { mainHandler.instance() }
        mainHandler.load()

        if (ExpeditionaryHardcore.cydoniaMode) {
            CydoniaModeConfig.setSource { cydoniaHandler.instance() }
            cydoniaHandler.load()
        }
        initialized = true

        // rewrite migrated file in YACL format (add comments etc)
        if (migrated) saveConfig()
    }

    fun saveConfig() {
        check(initialized) { "No config loaded!" }
        mainHandler.save()
        if (ExpeditionaryHardcore.cydoniaMode) {
            cydoniaHandler.save()
        }
    }

    private fun <T> createHandler(configClass: Class<T>, id: String, fileName: String): ConfigClassHandler<T> =
        ConfigClassHandler.createBuilder(configClass)
            .id(Identifier.fromNamespaceAndPath(ExpeditionaryHardcore.MOD_ID, id))
            .serializer { config ->
                GsonConfigSerializerBuilder.create(config)
                    .setPath(YACLPlatform.getConfigDir().resolve("$fileName.json5"))
                    .setJson5(true)
                    .build()
            }
            .build()
}
