package it.marcozanetti.androidapilevels.apilevelslist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.marcozanetti.androidapilevels.apilevelslist.model.DefaultDataProvider
import it.marcozanetti.androidapilevels.apilevelslist.model.APILevelsRepository
import it.marcozanetti.androidapilevels.apilevelslist.model.APILevelsRepositoryImpl
import it.marcozanetti.androidapilevels.apilevelslist.model.SingleAPILevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Status filter applied on top of the text search. */
enum class StatusFilter { ALL, SUPPORTED, UNSUPPORTED }

/**
 * UI state for the API levels screen.
 */
data class ApiLevelsUiState(
    val isLoading: Boolean = true,
    val items: List<SingleAPILevel> = DefaultDataProvider.data,
    val hasNetworkError: Boolean = false,
    val statusFilter: StatusFilter = StatusFilter.ALL
)

/**
 * ViewModel for the API levels screen.
 * Annotated with @JvmOverloads to ensure a zero-arg constructor is generated
 * for reflection-based instantiation by ViewModelProvider.
 */
class ApiLevelsViewModel @JvmOverloads constructor(
    private val repository: APILevelsRepository? = APILevelsRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApiLevelsUiState())
    val uiState: StateFlow<ApiLevelsUiState> = _uiState.asStateFlow()
    private var allItems: List<SingleAPILevel> = DefaultDataProvider.data
    private var query: String = ""

    init {
        if (repository != null) {
            retrieveApiLevelData()
        }
    }

    companion object {
        /** The local list, with what the web says of each level, plus the levels only the web knows; newest first. */
        internal fun mergeLevels(defaults: List<SingleAPILevel>, web: List<SingleAPILevel>): List<SingleAPILevel> =
            (defaults + web).associateBy { it.apiLevelStart }.values.sortedByDescending { it.apiLevelStart }

        /** Named factory method for tests, using a static list of data. */
        fun createForTest(testData: List<SingleAPILevel>): ApiLevelsViewModel {
            return ApiLevelsViewModel(null).apply {
                this.allItems = testData
                this._uiState.update { it.copy(isLoading = false, items = testData, hasNetworkError = false) }
            }
        }
    }

    /**
     * Shows the list saved last time, then asks the web for a new one when that is missing or a day old.
     * An error is reported only when there is nothing saved: offline, the saved list is as good as it gets.
     */
    fun retrieveApiLevelData() {
        viewModelScope.launch {
            val source = repository ?: return@launch
            _uiState.update { it.copy(isLoading = true, hasNetworkError = false) }
            val cached = source.getCachedLevels()
            if (cached != null) show(cached)
            if (cached != null && source.isCacheFresh()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }
            try {
                show(source.getAPILevelsCompose())
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, hasNetworkError = cached == null) }
            }
        }
    }

    private fun show(web: List<SingleAPILevel>) {
        allItems = mergeLevels(DefaultDataProvider.data, web)
        _uiState.update { it.copy(items = applyFilters(allItems, query, it.statusFilter)) }
    }

    /** Clears the text search; the status filter is kept. */
    fun resetData() {
        query = ""
        _uiState.update { it.copy(items = applyFilters(allItems, query, it.statusFilter)) }
    }

    /** Filters the list by [query] across all fields of SingleAPILevel. */
    fun filterData(query: String) {
        this.query = query
        _uiState.update { it.copy(items = applyFilters(allItems, query, it.statusFilter)) }
    }

    /** Filters the list by support status, combined with the current text search. */
    fun setStatusFilter(filter: StatusFilter) {
        _uiState.update { it.copy(statusFilter = filter, items = applyFilters(allItems, query, filter)) }
    }

    private fun applyFilters(
        source: List<SingleAPILevel>,
        query: String,
        status: StatusFilter
    ): List<SingleAPILevel> = source.filter { item ->
        val statusOk = when (status) {
            StatusFilter.ALL -> true
            StatusFilter.SUPPORTED -> item.supported
            StatusFilter.UNSUPPORTED -> !item.supported
        }
        statusOk && (query.isBlank() || item.matches(query))
    }

    private fun SingleAPILevel.matches(query: String): Boolean =
        versionNumber.contains(query, ignoreCase = true) ||
            codeName.contains(query, ignoreCase = true) ||
            releaseDate.contains(query, ignoreCase = true) ||
            apiLevelStart.toString().contains(query, ignoreCase = true) ||
            apiLevelEnd.toString().contains(query, ignoreCase = true) ||
            (apiName?.contains(query, ignoreCase = true) ?: false)
}
