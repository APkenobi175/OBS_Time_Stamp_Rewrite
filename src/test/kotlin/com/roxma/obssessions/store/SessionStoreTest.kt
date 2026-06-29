package com.roxma.obssessions.store

import com.roxma.obssessions.model.Session
import com.roxma.obssessions.model.Timestamp
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class SessionStoreTest {

    private val store = SessionStore()

    @Test
    fun `resolveOutputPath from OBS path strips extension and adds json`() {
        val result = store.resolveOutputPath("""C:\Videos\2026-06-29 14-31-22.mkv""")
        assertTrue(result is SessionStore.PathResolution.FromObs)
        assertEquals("2026-06-29 14-31-22.json", (result as SessionStore.PathResolution.FromObs).path.fileName.toString())
    }

    @Test
    fun `resolveOutputPath returns NeedsFallback when null`() {
        val result = store.resolveOutputPath(null)
        assertTrue(result is SessionStore.PathResolution.NeedsFallback)
    }

    @Test
    fun `resolveOutputPath places json next to video`() {
        val result = store.resolveOutputPath("""D:\Recordings\stream.mp4""")
        val fromObs = result as SessionStore.PathResolution.FromObs
        assertEquals("D:\\Recordings", fromObs.path.parent.toString())
        assertEquals("stream.json", fromObs.path.fileName.toString())
    }

    @Test
    fun `fallbackPath uses M-D-YY(SessionN) format`() {
        val tmpDir = Files.createTempDirectory("sessiontest")
        val date = LocalDate.of(2026, 6, 29)
        val path = store.fallbackPath(tmpDir, date)
        assertEquals("6-29-26(Session1).json", path.fileName.toString())
    }

    @Test
    fun `fallbackPath increments session number when file exists`() {
        val tmpDir = Files.createTempDirectory("sessiontest")
        val date = LocalDate.of(2026, 2, 28)

        tmpDir.resolve("2-28-26(Session1).json").writeText("[]")
        tmpDir.resolve("2-28-26(Session2).json").writeText("[]")

        val path = store.fallbackPath(tmpDir, date)
        assertEquals("2-28-26(Session3).json", path.fileName.toString())
    }

    @Test
    fun `save and load round trip preserves timestamps and comments`() {
        val tmpDir = Files.createTempDirectory("sessiontest")
        val outPath = tmpDir.resolve("test.json")

        val session = Session(
            date = LocalDate.of(2026, 6, 29),
            number = 1,
            timestamps = listOf(
                Timestamp(elapsed = 5.minutes + 30.seconds, comment = "funny moment"),
                Timestamp(elapsed = 1.hours + 23.minutes + 45.seconds, comment = ""),
                Timestamp(elapsed = 0.seconds, comment = "start"),
            ),
        )

        store.save(session, outPath)
        val loaded = store.load(outPath)

        assertEquals(session.timestamps.size, loaded.size)
        session.timestamps.forEachIndexed { i, ts ->
            assertEquals(ts.elapsed, loaded[i].elapsed)
            assertEquals(ts.comment, loaded[i].comment)
        }
    }

    @Test
    fun `save does nothing when session has no timestamps`() {
        val tmpDir = Files.createTempDirectory("sessiontest")
        val outPath = tmpDir.resolve("empty.json")
        val session = Session()

        store.save(session, outPath)

        assertTrue(!outPath.toFile().exists())
    }

    @Test
    fun `load reads Python-format file correctly`() {
        val tmpDir = Files.createTempDirectory("sessiontest")
        val file = tmpDir.resolve("2-28-26(Session1).json")
        file.writeText("""
            [
              {"timestamp": "00:05:30", "comment": "got em"},
              {"timestamp": "01:23:45", "comment": ""}
            ]
        """.trimIndent())

        val loaded = store.load(file)

        assertEquals(2, loaded.size)
        assertEquals(5.minutes + 30.seconds, loaded[0].elapsed)
        assertEquals("got em", loaded[0].comment)
        assertEquals(1.hours + 23.minutes + 45.seconds, loaded[1].elapsed)
        assertEquals("", loaded[1].comment)
    }

    @Test
    fun `listSessionFiles returns files newest first`() {
        val tmpDir = Files.createTempDirectory("sessiontest")

        val file1 = tmpDir.resolve("1-1-26(Session1).json")
        file1.writeText("[]")
        Thread.sleep(50)
        val file2 = tmpDir.resolve("1-1-26(Session2).json")
        file2.writeText("[]")

        val listed = store.listSessionFiles(tmpDir)

        assertTrue(listed.isNotEmpty())
        assertEquals(file2.fileName.toString(), listed[0].fileName.toString())
    }

    @Test
    fun `listSessionFiles returns empty for nonexistent dir`() {
        val noDir = Path.of("C:\\definitely_does_not_exist_12345")
        assertEquals(emptyList(), store.listSessionFiles(noDir))
    }
}
