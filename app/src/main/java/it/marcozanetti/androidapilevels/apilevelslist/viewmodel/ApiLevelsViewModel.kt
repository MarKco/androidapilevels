package it.marcozanetti.androidapilevels.apilevelslist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.marcozanetti.androidapilevels.apilevelslist.model.DefaultDataProvider
import it.marcozanetti.androidapilevels.apilevelslist.model.APILevelsRepository
import it.marcozanetti.androidapilevels.apilevelslist.model.APILevelsRepositoryImpl
import it.marcozanetti.androidapilevels.apilevelslist.model.SingleAPILevel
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

    /**
     * Named factory method for tests, using a static list of data.
     */
    companion object {
        fun createForTest(testData: List<SingleAPILevel>): ApiLevelsViewModel {
            return ApiLevelsViewModel(null).apply {
                this.allItems = testData
                this._uiState.update { it.copy(isLoading = false, items = testData, hasNetworkError = false) }
            }
        }
    }

    /**
     * Fetches data from the network. Falls back to local default data on error.
     */
    fun retrieveApiLevelData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasNetworkError = false) }
            try {
                val data = repository?.getAPILevelsCompose()
                data?.let { webData ->
                    // Merge web data with DefaultDataProvider.data
                    val webDataMap = webData.associateBy { it.apiLevelStart }
                    val mergedList = DefaultDataProvider.data.map { defaultItem ->
                        webDataMap[defaultItem.apiLevelStart] ?: defaultItem
                    }
                    allItems = mergedList
                    _uiState.update { it.copy(isLoading = false, items = applyFilters(mergedList, query, it.statusFilter)) }
                }
            } catch (e: Exception) {
                allItems = DefaultDataProvider.data
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        items = applyFilters(DefaultDataProvider.data, query, it.statusFilter),
                        hasNetworkError = true
                    )
                }
            }
        }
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
