package com.filloax.exphardcore.config

import dev.isxander.yacl3.config.v2.api.SerialEntry
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen
import dev.isxander.yacl3.config.v2.api.autogen.StringField
import dev.isxander.yacl3.config.v2.api.autogen.TickBox

class CydoniaModeConfig {
    @SerialEntry(comment = "Config format version, do not change")
    var configVersion = CONFIG_VERSION

    @SerialEntry
    @AutoGen(category = CYDONIA)
    @TickBox
    var sendInfoToApibalego = true

    @SerialEntry(comment = "The main player for the server-wide team, by name or UUID. " +
        "Everyone else respawns near them. Empty = no forced main.")
    @AutoGen(category = CYDONIA)
    @StringField
    var mainPlayer = ""

    companion object {
        const val CONFIG_VERSION = 1
        private const val CYDONIA = "cydonia"
        private val defaults = CydoniaModeConfig()

        @Volatile
        private var source: () -> CydoniaModeConfig = { defaults }

        internal fun get() = source()

        internal fun setSource(source: () -> CydoniaModeConfig) {
            this.source = source
        }
    }
}

val cydoniaModeConfig: CydoniaModeConfig get() = CydoniaModeConfig.get()
