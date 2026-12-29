package it.marcozanetti.androidapilevels.apilevelslist.model

/** Where the list of API levels comes from. */
interface APILevelsRepository {
    /** The list as last read from the web, null when there is none yet. */
    suspend fun getCachedLevels(): List<SingleAPILevel>?

    /** True when the cached list is recent enough not to ask the web again. */
    suspend fun isCacheFresh(): Boolean

    /** Reads the list from the web. Throws when it can't. */
    suspend fun getAPILevelsCompose(): List<SingleAPILevel>
}
