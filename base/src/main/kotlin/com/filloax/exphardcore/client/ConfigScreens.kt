package com.filloax.exphardcore.client

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.config.ExpeditionaryHardcoreConfigHandler
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.YetAnotherConfigLib
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.contents.TranslatableContents

object ConfigScreens {
    // Main config fields that do nothing in cydonia mode
    // so people don't panic
    private val HIDDEN_IN_CYDONIA = setOf(
        "addMusicDiscsToLoot",
    )

    fun create(parent: Screen?): Screen {
        val main = ExpeditionaryHardcoreConfigHandler.mainHandler.generateGui()
        if (!ExpeditionaryHardcore.cydoniaMode) {
            return main.generateScreen(parent)
        }

        val cydonia = ExpeditionaryHardcoreConfigHandler.cydoniaHandler.generateGui()
        return YetAnotherConfigLib.createBuilder()
            .title(main.title())
            .categories(main.categories().map(::removeHiddenOptions) + cydonia.categories())
            .save {
                main.saveFunction().run()
                cydonia.saveFunction().run()
            }
            .build()
            .generateScreen(parent)
    }

    // Big ugly thing to hide options in cydonia mode
    private fun removeHiddenOptions(category: ConfigCategory): ConfigCategory {
        val builder = ConfigCategory.createBuilder()
            .name(category.name())
            .tooltip(category.tooltip())
        category.groups().forEach { group ->
            val options = group.options().filterNot(::isHiddenInCydonia)
            if (group.isRoot) {
                builder.options(options)
            } else if (options.isNotEmpty()) {
                builder.group(
                    OptionGroup.createBuilder()
                        .name(group.name())
                        .description(group.description())
                        .collapsed(group.collapsed())
                        .options(options)
                        .build()
                )
            }
        }
        return builder.build()
    }

    // autogen option names are "yacl3.config.<config id>.<field name>"
    private fun isHiddenInCydonia(option: Option<*>): Boolean {
        val key = (option.name().contents as? TranslatableContents)?.key ?: return false
        return key.substringAfterLast('.') in HIDDEN_IN_CYDONIA
    }
}
