package it.marcozanetti.androidapilevels.apilevelslist.model

import java.io.File
import java.io.IOException

/**
 * The last list read from the web, kept as it was (before the local data is added to it), so that an app update
 * with better local data applies to it too. One level per line: codename, version and level, separated by tabs.
 */
class ApiLevelsCache(private val file: File) {

    /** Null when there is none, or it can't be read. */
    fun read(): List<SingleAPILevel>? = try {
        file.takeIf { it.exists() }?.readLines()?.mapNotNull { line ->
            val fields = line.split('\t')
            val level = fields.getOrNull(2)?.toFloatOrNull() ?: return@mapNotNull null
            SingleAPILevel(fields[0], fields[1], "", true, level, level)
        }?.ifEmpty { null }
    } catch (_: IOException) {
        null
    }

    /** Written aside first, so that an interruption leaves the previous one. A failure is not worth losing the list for. */
    fun write(levels: List<SingleAPILevel>) {
        try {
            val tmp = File(file.path + ".tmp")
            tmp.writeText(levels.joinToString("\n") { "${it.codeName.clean()}\t${it.versionNumber.clean()}\t${it.apiLevelStart}" })
            if (!tmp.renameTo(file)) tmp.delete()
        } catch (_: IOException) {
        }
    }

    /** Read from the web less than [MAX_AGE_MS] ago: no need to ask again. A clock set back counts as old. */
    fun isFresh(now: Long = System.currentTimeMillis()): Boolean =
        file.exists() && now - file.lastModified() in 0 until MAX_AGE_MS

    private fun String.clean() = replace('\t', ' ').replace('\n', ' ')

    companion object {
        const val MAX_AGE_MS = 24L * 60 * 60 * 1000
    }
}
