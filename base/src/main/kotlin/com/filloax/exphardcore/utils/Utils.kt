package com.filloax.exphardcore.utils

import com.filloax.exphardcore.ExpeditionaryHardcore
import net.minecraft.resources.Identifier
import java.util.Properties
import java.util.UUID
import kotlin.random.Random

fun id(str: String): Identifier {
    return Identifier.fromNamespaceAndPath(ExpeditionaryHardcore.MOD_ID, str)
}

fun loadPropertiesFile(fileName: String): Map<String, String> {
    val properties = Properties()

    val classLoader = Thread.currentThread().contextClassLoader
    val inputStream = classLoader.getResourceAsStream(fileName)
        ?: throw IllegalArgumentException("Properties file not found: $fileName")

    inputStream.use {
        properties.load(it)
    }

    return properties.stringPropertyNames().associateWith { properties.getProperty(it) }
}

fun randomFor(id: UUID, salt: Long = 0): Random =
    Random(id.mostSignificantBits xor id.leastSignificantBits xor salt)