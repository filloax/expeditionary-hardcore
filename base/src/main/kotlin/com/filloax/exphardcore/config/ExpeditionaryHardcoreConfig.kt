package com.filloax.exphardcore.config

import com.filloax.exphardcore.respawn.RespawnConfigDefaults
import dev.isxander.yacl3.config.v2.api.SerialEntry
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen
import dev.isxander.yacl3.config.v2.api.autogen.EnumCycler
import dev.isxander.yacl3.config.v2.api.autogen.IntField
import dev.isxander.yacl3.config.v2.api.autogen.TickBox

class ExpeditionaryHardcoreConfig {
    //#region Main
    @SerialEntry(comment = "Config format version, do not change")
    var configVersion = CONFIG_VERSION

    @SerialEntry(comment = "Max number of lives, after which game over. 0=infinite")
    @AutoGen(category = MAIN)
    @IntField
    var maxLives = 15

    @SerialEntry(comment = "Allow players to change their character name after creation")
    @AutoGen(category = MAIN)
    @TickBox
    var allowChangingName = false

    @SerialEntry(comment = "Prevent the Expeditioner's Logbook from being dropped")
    @AutoGen(category = MAIN)
    @TickBox
    var preventLogbookDrop = true

    @SerialEntry(comment = "Replace the player model every life")
    @AutoGen(category = MAIN)
    @TickBox
    var replacePlayerModel = true

    @SerialEntry(comment = "Give each new character a random minor quirk")
    @AutoGen(category = MAIN)
    @TickBox
    var enableLifeQuirks = true

    @SerialEntry(comment = "Reset ender chest for player on death")
    @AutoGen(category = MAIN)
    @TickBox
    var resetEnderChest = true

    @SerialEntry(comment = "Delete the amount of items specified in removeItemsPercent on death, except the logbook (false=drop as normal)")
    @AutoGen(category = MAIN)
    @TickBox
    var deleteItemsOnDeath = true

    @SerialEntry(comment = "Percentage of items to remove if deleteItemsOnDeath=true")
    @AutoGen(category = MAIN)
    @IntField
    var removeItemsPercent: Int = 67

//    @SerialEntry(comment = "Replace some items with trash if deleteItemsOnDeath=true (metal->nugget, etc.)")
//    @AutoGen(category = MAIN)
//    @TickBox
//    var removeItemsReplaceTrash = true

    @SerialEntry(comment = "Set time to day on respawn with new character (only SSP/if only player in server)")
    @AutoGen(category = MAIN)
    @TickBox
    var setDayOnRespawn = false

    @SerialEntry(comment = "Shows character's life stats on death screen")
    @AutoGen(category = MAIN)
    @TickBox
    var statsOnDeathScreen = true

    @SerialEntry(comment = "Use a custom hearts icon (needs resource pack, not provided currently)")
    @AutoGen(category = MAIN)
    @TickBox
    var enableCustomHeartsIcon = false

    @SerialEntry(comment = "Replace respawn text in death screen in Expedition mode")
    @AutoGen(category = MAIN)
    @TickBox
    var replaceDeathScreenRespawnText = true

    @SerialEntry(comment = "Add music discs to vanilla structure loot")
    @AutoGen(category = MAIN)
    @TickBox
    var addMusicDiscsToLoot = true

    //#endregion

    //#region Respawn

    @SerialEntry
    @AutoGen(category = RESPAWN)
    @IntField
    var respawnRadiusMin = RespawnConfigDefaults.respawnRadiusMin

    @SerialEntry
    @AutoGen(category = RESPAWN)
    @IntField
    var respawnRadiusMax = RespawnConfigDefaults.respawnRadiusMax

    @SerialEntry(comment = "Only used if respawnCenter is not set to LAST_RESPAWN_POINT.")
    @AutoGen(category = RESPAWN)
    @IntField
    var minDistanceFromLastRespawn = RespawnConfigDefaults.minDistanceFromLastRespawn

    // Keep in sync with the enums

    @SerialEntry(comment = "Valid values: WORLD_ORIGIN, STRONGHOLD, LAST_RESPAWN_POINT, DEATH_POS")
    @AutoGen(category = RESPAWN)
    @EnumCycler
    var respawnCenter = RespawnConfigDefaults.respawnCenter

    @SerialEntry(comment = "Valid values: UNIFORM, NEARER_MORE_LIKELY, FURTHER_MORE_LIKELY, MIDPOINT_MORE_LIKELY")
    @AutoGen(category = RESPAWN)
    @EnumCycler
    var respawnDistribution = RespawnConfigDefaults.respawnDistribution

    @SerialEntry(comment = "Only used if respawnDistribution is set to MIDPOINT_MORE_LIKELY. " +
        "Distance from the center where respawns are more likely to happen. " +
        "Set to -1 to use the halfway point between respawnRadiusMin and respawnRadiusMax.")
    @AutoGen(category = RESPAWN)
    @IntField
    var respawnDistributionMidpoint = RespawnConfigDefaults.respawnDistributionMidpoint

    @SerialEntry
    @AutoGen(category = RESPAWN)
    @TickBox
    var avoidOceans = RespawnConfigDefaults.avoidOceans

    @SerialEntry(comment = "If Distant Horizons is loaded: seconds it gets disabled after respawning elsewhere. " +
        "0 disables this. Used to avoid LoD islands, etc")
    @AutoGen(category = RESPAWN)
    @IntField
    var respawnDistantHorizonsDisableSeconds = 30

    //#endregion

    //#region Multiplayer

    @SerialEntry(comment = "Enable team play: teammates respawn near their team's main player. " +
        "Always on in cydonia mode.")
    @AutoGen(category = MULTIPLAYER)
    @TickBox
    var enableTeams = false

    @SerialEntry
    @AutoGen(category = MULTIPLAYER)
    @IntField
    var teammateRespawnRadiusMin = 64

    @SerialEntry
    @AutoGen(category = MULTIPLAYER)
    @IntField
    var teammateRespawnRadiusMax = 128

    //#endregion

    companion object {
        // Bump when changing the file layout, adding a step in ConfigMigrations.main
        const val CONFIG_VERSION = 2
        private const val MAIN = "main"
        private const val RESPAWN = "respawn"
        private const val MULTIPLAYER = "multiplayer"
        private val defaults = ExpeditionaryHardcoreConfig()

        @Volatile
        private var source: () -> ExpeditionaryHardcoreConfig = { defaults }

        @JvmStatic
        fun get() = source()

        internal fun setSource(source: () -> ExpeditionaryHardcoreConfig) {
            this.source = source
        }
    }
}

val exphardcoreConfig: ExpeditionaryHardcoreConfig get() = ExpeditionaryHardcoreConfig.get()
