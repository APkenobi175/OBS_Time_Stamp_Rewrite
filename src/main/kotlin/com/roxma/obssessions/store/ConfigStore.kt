package com.roxma.obssessions.store

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import net.harawata.appdirs.AppDirsFactory
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

private const val APP_NAME = "OBSSessions"
private const val APP_AUTHOR = "RoxmaStudiosLLC"

@Serializable
data class AppConfig(
    val host: String = "localhost",
    val port: Int = 4455,
    val password: String = "JimBob123",
    val hotkey: String = "f12",
    val saveDir: String = "",
    val geometry: String = "",
    val silentClose: Boolean = true,
)

class ConfigStore(
    private val configPath: Path = defaultConfigPath(),
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    fun load(): AppConfig {
        var config = AppConfig()
        var needsWrite = false

        if (configPath.exists()) {
            try {
                config = json.decodeFromString<AppConfig>(configPath.readText())
            } catch (_: Exception) {
                needsWrite = true
            }
        } else {
            needsWrite = true
        }

        if (config.saveDir.isBlank()) {
            val sessionsDir = defaultSessionsDir()
            Files.createDirectories(sessionsDir)
            config = config.copy(saveDir = sessionsDir.toString())
            needsWrite = true
        }

        if (needsWrite) {
            save(config)
        }
        return config
    }

    fun save(config: AppConfig) {
        configPath.parent?.createDirectories()
        configPath.writeText(json.encodeToString(config))
    }

    companion object {
        fun defaultConfigPath(): Path {
            val appDirs = AppDirsFactory.getInstance()
            return Path.of(appDirs.getUserConfigDir(APP_NAME, null, APP_AUTHOR)) / "config.json"
        }

        fun defaultSessionsDir(): Path {
            val appDirs = AppDirsFactory.getInstance()
            return Path.of(appDirs.getUserDataDir(APP_NAME, null, APP_AUTHOR)) / "Sessions"
        }
    }
}

private operator fun Path.div(other: String): Path = resolve(other)
