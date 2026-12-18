package com.filloax.exphardcore.config

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path

// Old files in the layout Resourceful Config 6 writes
class ConfigMigrationsTest {
    @TempDir
    lateinit var dir: Path

    private val rcMainFile = """
        {
          // The version of the config file. Do not change this unless you know what you are doing.
          "rconfig:version": 0,
          // Allow players to change their character name after creation
          "allowChangingName": true,
          // Prevent the Expeditioner's Logbook from being dropped
          "preventLogbookDrop": false,
          "replacePlayerModel": true,
          "enableLifeQuirks": false,
          "resetEnderChest": true,
          "enableCustomHeartsIcon": true,
          "respawn": {
            "respawnRadiusMin": 250,
            "respawnRadiusMax": 900,
            "minDistanceFromLastRespawn": 120,
            // Valid Values: WORLD_ORIGIN, STRONGHOLD, LAST_RESPAWN_POINT, DEATH_POS
            "respawnCenter": "DEATH_POS",
            // Valid Values: UNIFORM, NEARER_MORE_LIKELY, FURTHER_MORE_LIKELY, MIDPOINT_MORE_LIKELY
            "respawnDistribution": "nearer_more_likely",
            "respawnDistributionMidpoint": 400,
            "avoidOceans": false,
            "respawnDistantHorizonsDisableSeconds": 45
          },
          "multiplayer": {
            "enableTeams": true,
            "teammateRespawnRadiusMin": 70,
            "teammateRespawnRadiusMax": 140
          }
        }
    """.trimIndent()

    private val rcCydoniaFile = """
        {
          "rconfig:version": 0,
          "sendInfoToApibalego": false,
          // The main player for the server-wide team, by name or UUID.
          "mainPlayer": "Cydonia"
        }
    """.trimIndent()

    private fun read(name: String): JsonObject = JsonParser.parseString(Files.readString(dir.resolve(name))).asJsonObject

    @Test
    fun `resourceful config main file is ported to the flat format`() {
        Files.writeString(dir.resolve("exphardcore.jsonc"), rcMainFile)

        assertTrue(ConfigMigrations.migrateAll(dir))

        val json = read(ConfigMigrations.MAIN_FILE)
        assertEquals(ExpeditionaryHardcoreConfig.CONFIG_VERSION, json["configVersion"].asInt)
        assertFalse(json.has("rconfig:version"))
        assertFalse(json.has("respawn"))
        assertFalse(json.has("multiplayer"))
        assertTrue(json["allowChangingName"].asBoolean)
        assertFalse(json["preventLogbookDrop"].asBoolean)
        assertEquals(250, json["respawnRadiusMin"].asInt)
        assertEquals("DEATH_POS", json["respawnCenter"].asString)
        assertEquals("NEARER_MORE_LIKELY", json["respawnDistribution"].asString)
        assertEquals(45, json["respawnDistantHorizonsDisableSeconds"].asInt)
        assertTrue(json["enableTeams"].asBoolean)
        assertEquals(140, json["teammateRespawnRadiusMax"].asInt)
        assertFalse(Files.exists(dir.resolve("exphardcore.jsonc")))
        assertEquals(rcMainFile, Files.readString(dir.resolve("exphardcore.jsonc.old")))
    }

    @Test
    fun `ported main file only has config class fields`() {
        Files.writeString(dir.resolve("exphardcore.jsonc"), rcMainFile)
        ConfigMigrations.migrateAll(dir)

        val fields = ExpeditionaryHardcoreConfig::class.java.declaredFields
            .filter { !Modifier.isStatic(it.modifiers) }.map { it.name }.toSet()
        val unknown = read(ConfigMigrations.MAIN_FILE).keySet() - fields
        assertTrue(unknown.isEmpty(), "Ported keys not in config class: $unknown")
    }

    @Test
    fun `ported main file deserializes into the config class`() {
        Files.writeString(dir.resolve("exphardcore.jsonc"), rcMainFile)
        ConfigMigrations.migrateAll(dir)

        // YACL deserializes with plain Gson
        val config = Gson().fromJson(Files.readString(dir.resolve(ConfigMigrations.MAIN_FILE)), ExpeditionaryHardcoreConfig::class.java)

        assertEquals(900, config.respawnRadiusMax)
        assertEquals("DEATH_POS", config.respawnCenter.name)
        assertEquals("NEARER_MORE_LIKELY", config.respawnDistribution.name)
        assertEquals(ExpeditionaryHardcoreConfig.CONFIG_VERSION, config.configVersion)
    }

    @Test
    fun `cydonia file is ported`() {
        Files.writeString(dir.resolve("exphardcore_cydonia.jsonc"), rcCydoniaFile)

        assertTrue(
            ConfigMigrations.cydonia.migrate(
                dir.resolve(ConfigMigrations.CYDONIA_FILE),
                listOf(dir.resolve("exphardcore_cydonia.jsonc")),
            )
        )

        val config = Gson().fromJson(read(ConfigMigrations.CYDONIA_FILE), CydoniaModeConfig::class.java)
        assertEquals("Cydonia", config.mainPlayer)
        assertFalse(config.sendInfoToApibalego)
        assertEquals(CydoniaModeConfig.CONFIG_VERSION, config.configVersion)
    }

    private fun v1File(dropItemsOnDeath: String?) = JsonObject().apply {
        addProperty("configVersion", 1)
        addProperty("allowChangingName", true)
        dropItemsOnDeath?.let { add("dropItemsOnDeath", JsonParser.parseString(it)) }
    }.toString()

    @Test
    fun `v1 dropItemsOnDeath is inverted into deleteItemsOnDeath`() {
        Files.writeString(dir.resolve(ConfigMigrations.MAIN_FILE), v1File("false"))

        assertTrue(ConfigMigrations.migrateAll(dir))

        val json = read(ConfigMigrations.MAIN_FILE)
        assertEquals(ExpeditionaryHardcoreConfig.CONFIG_VERSION, json["configVersion"].asInt)
        assertFalse(json.has("dropItemsOnDeath"))
        assertTrue(json["deleteItemsOnDeath"].asBoolean)
        assertTrue(json["allowChangingName"].asBoolean)
    }

    @Test
    fun `v1 without dropItemsOnDeath keeps default deleteItemsOnDeath`() {
        Files.writeString(dir.resolve(ConfigMigrations.MAIN_FILE), v1File(null))
        assertTrue(ConfigMigrations.migrateAll(dir))
        assertFalse(read(ConfigMigrations.MAIN_FILE).has("deleteItemsOnDeath"))

        Files.writeString(dir.resolve(ConfigMigrations.MAIN_FILE), v1File("null"))
        assertTrue(ConfigMigrations.migrateAll(dir))
        val json = read(ConfigMigrations.MAIN_FILE)
        assertFalse(json.has("dropItemsOnDeath"))
        assertFalse(json.has("deleteItemsOnDeath"))
    }

    @Test
    fun `already ported file is not touched`() {
        Files.writeString(dir.resolve("exphardcore.jsonc"), rcMainFile)
        ConfigMigrations.migrateAll(dir)
        val after = Files.readString(dir.resolve(ConfigMigrations.MAIN_FILE))

        assertFalse(ConfigMigrations.migrateAll(dir))
        assertEquals(after, Files.readString(dir.resolve(ConfigMigrations.MAIN_FILE)))
    }
}
