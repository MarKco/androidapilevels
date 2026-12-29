package it.marcozanetti.androidapilevels.apilevelslist.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ApiLevelsCacheTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file get() = File(folder.root, "levels.tsv")

    @Test
    fun givesBackWhatWasWritten() {
        val levels = listOf(SingleAPILevel("Android18", "18", "", true, 38f, 38f), SingleAPILevel("Android16 QPR2", "16", "", true, 36.1f, 36.1f))
        ApiLevelsCache(file).write(levels)
        assertEquals(levels, ApiLevelsCache(file).read())
    }

    @Test
    fun missingOrRuinedFileIsNoCache() {
        assertNull(ApiLevelsCache(file).read())
        file.writeText("<html>nothing here</html>")
        assertNull(ApiLevelsCache(file).read())
    }

    @Test
    fun isFreshForADay() {
        val cache = ApiLevelsCache(file)
        assertFalse(cache.isFresh())
        cache.write(listOf(SingleAPILevel("Pie", "9", "", true, 28f, 28f)))
        val written = file.lastModified()
        assertTrue(cache.isFresh(written + ApiLevelsCache.MAX_AGE_MS - 1))
        assertFalse(cache.isFresh(written + ApiLevelsCache.MAX_AGE_MS))
        assertFalse(cache.isFresh(written - 1))
    }
}
