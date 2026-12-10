package com.filloax.exphardcore.client

import com.filloax.exphardcore.ExpeditionaryHardcore
import com.filloax.exphardcore.config.ExpeditionaryHardcoreConfigHandler
import dev.isxander.yacl3.api.YetAnotherConfigLib
import net.minecraft.client.gui.screens.Screen

object ConfigScreens {
    fun create(parent: Screen?): Screen {
        val main = ExpeditionaryHardcoreConfigHandler.mainHandler.generateGui()
        if (!ExpeditionaryHardcore.cydoniaMode) {
            return main.generateScreen(parent)
        }

        val cydonia = ExpeditionaryHardcoreConfigHandler.cydoniaHandler.generateGui()
        return YetAnotherConfigLib.createBuilder()
            .title(main.title())
            .categories(main.categories() + cydonia.categories())
            .save {
                main.saveFunction().run()
                cydonia.saveFunction().run()
            }
            .build()
            .generateScreen(parent)
    }
}
