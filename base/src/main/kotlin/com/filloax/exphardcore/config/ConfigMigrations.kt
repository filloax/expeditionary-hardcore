package com.filloax.exphardcore.config

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.fxlib.api.config.configMigrator
import com.filloax.fxlib.api.config.flattenObject
import java.nio.file.Path

// Ports old config files pre-yacl
object ConfigMigrations {
    const val MAIN_FILE = "exphardcore.json5"
    const val CYDONIA_FILE = "exphardcore_cydonia.json5"
    private const val RC_VERSION_KEY = "rconfig:version"

    private val ENUM_FIELDS = listOf("respawnCenter", "respawnDistribution")

    val main = configMigrator {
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
    }

    val cydonia = configMigrator {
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
