package com.filloax.exphardcore.config

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.fxlib.api.config.configMigrator
import com.filloax.fxlib.api.config.flattenObject
import java.nio.file.Path

object ConfigMigrations {
    const val MAIN_FILE = "exphardcore.json5"
    const val CYDONIA_FILE = "exphardcore_cydonia.json5"
    private const val RC_VERSION_KEY = "rconfig:version"

    private val ENUM_FIELDS = listOf("respawnCenter", "respawnDistribution")

    val main = configMigrator {
        // 0 -> 1: Resourceful Config -> YACL
        step { json ->
            json.remove(RC_VERSION_KEY)
            // rconfig supported subobjects, yacl nope
            json.flattenObject("respawn")
            json.flattenObject("multiplayer")
            // Resourceful Config accepted enum names in any casing, base Gson wants uppercase
            for (key in ENUM_FIELDS) {
                json.get(key)?.let { json.addProperty(key, it.asString.uppercase()) }
            }
        }
        // 1 -> 2: dropItemsOnDeath -> deleteItemsOnDeath
        step { json ->
            json.remove("dropItemsOnDeath")?.takeUnless { it.isJsonNull }?.let {
                ExpeditionaryHardcore.LOGGER.warn("dropItemsOnDeath is deprecated, changing to deleteItemsOnDeath")
                json.addProperty("deleteItemsOnDeath", !it.asBoolean)
            }
        }
    }

    val cydonia = configMigrator {
        // 0 -> 1: Resourceful Config -> YACL
        step { json -> json.remove(RC_VERSION_KEY) }
    }

    fun migrateAll(configDir: Path): Boolean {
        var migrated = main.migrate(
            configDir.resolve(MAIN_FILE),
            listOf(configDir.resolve("exphardcore.jsonc")),
        )
        if (ExpeditionaryHardcore.cydoniaMode) {
            migrated = cydonia.migrate(
                configDir.resolve(CYDONIA_FILE),
                listOf(configDir.resolve("exphardcore_cydonia.jsonc")),
            ) || migrated
        }
        return migrated
    }
}
