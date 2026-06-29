package com.roxma.obssessions.store

import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import java.nio.file.Files

class ConfigStoreTest {

    @Test
    fun `load returns defaults when file is missing`() {
        val tmpDir = Files.createTempDirectory("configtest")
        val configPath = tmpDir.resolve("config.json")
        val store = ConfigStore(configPath)

        val config = store.load()

        assertEquals("localhost", config.host)
        assertEquals(4455, config.port)
        assertEquals("f12", config.hotkey)
        assertTrue(config.silentClose)
        assertTrue(configPath.exists(), "config file should be created on first load")
    }

    @Test
    fun `load recovers from corrupt file`() {
        val tmpDir = Files.createTempDirectory("configtest")
        val configPath = tmpDir.resolve("config.json")
        configPath.writeText("not valid json!!!")
        val store = ConfigStore(configPath)

        val config = store.load()

        assertEquals("localhost", config.host)
        assertEquals(4455, config.port)
    }

    @Test
    fun `round trip preserves config`() {
        val tmpDir = Files.createTempDirectory("configtest")
        val configPath = tmpDir.resolve("config.json")
        val store = ConfigStore(configPath)

        val original = AppConfig(
            host = "192.168.1.100",
            port = 9999,
            password = "secret",
            hotkey = "f5",
            saveDir = tmpDir.toString(),
            geometry = "800x600+100+100",
            silentClose = false,
        )
        store.save(original)
        val loaded = store.load()

        assertEquals(original, loaded)
    }

    @Test
    fun `load fills in blank saveDir`() {
        val tmpDir = Files.createTempDirectory("configtest")
        val configPath = tmpDir.resolve("config.json")
        configPath.parent.createDirectories()
        configPath.writeText("""{"host":"localhost","port":4455,"password":"pw","hotkey":"f12","saveDir":"","geometry":"","silentClose":true}""")
        val store = ConfigStore(configPath)

        val config = store.load()

        assertTrue(config.saveDir.isNotBlank(), "saveDir should be filled with default")
    }
}
