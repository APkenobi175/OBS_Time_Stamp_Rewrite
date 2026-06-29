package com.roxma.obssessions.store

import com.roxma.obssessions.model.Session
import com.roxma.obssessions.model.Timestamp
import com.roxma.obssessions.model.parseHhMmSs
import com.roxma.obssessions.model.toHhMmSs
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.file.Path
import java.time.LocalDate
import kotlin.io.path.*

@Serializable
private data class TimestampDto(
    val timestamp: String,
    val comment: String = "",
)

class SessionStore {

    private val json = Json { prettyPrint = true }

    fun save(session: Session, outputPath: Path) {
        if (session.timestamps.isEmpty()) return
        outputPath.parent?.createDirectories()
        val dtos = session.timestamps.map { it.toDto() }
        outputPath.writeText(json.encodeToString(dtos))
    }

    fun load(path: Path): List<Timestamp> {
        val dtos = json.decodeFromString<List<TimestampDto>>(path.readText())
        return dtos.map { it.toModel() }
    }

    fun listSessionFiles(dir: Path): List<Path> {
        if (!dir.exists()) return emptyList()

        val fallbackPattern = Regex("""^\d{1,2}-\d{1,2}-\d{2}\(Session\d+\)\.json$""", RegexOption.IGNORE_CASE)

        return dir.listDirectoryEntries("*.json")
            .filter { file ->
                val name = file.name
                fallbackPattern.matches(name) || !fallbackPattern.matches(name)
            }
            .filter { it.isRegularFile() }
            .sortedByDescending { it.getLastModifiedTime() }
    }

    fun resolveOutputPath(obsOutputPath: String?): PathResolution {
        if (obsOutputPath != null) {
            val videoPath = Path.of(obsOutputPath)
            val stem = videoPath.nameWithoutExtension
            val jsonPath = videoPath.resolveSibling("$stem.json")
            return PathResolution.FromObs(jsonPath)
        }
        return PathResolution.NeedsFallback
    }

    fun fallbackPath(saveDir: Path, date: LocalDate = LocalDate.now()): Path {
        val dateStr = "${date.monthValue}-${date.dayOfMonth}-${date.year % 100}"
        var session = 1
        while (true) {
            val candidate = saveDir.resolve("$dateStr(Session$session).json")
            if (!candidate.exists()) return candidate
            session++
        }
    }

    sealed interface PathResolution {
        data class FromObs(val path: Path) : PathResolution
        data object NeedsFallback : PathResolution
    }

    private fun Timestamp.toDto() = TimestampDto(
        timestamp = elapsed.toHhMmSs(),
        comment = comment,
    )

    private fun TimestampDto.toModel() = Timestamp(
        elapsed = parseHhMmSs(timestamp),
        comment = comment,
    )
}
