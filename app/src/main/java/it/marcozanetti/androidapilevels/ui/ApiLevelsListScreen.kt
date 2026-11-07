package it.marcozanetti.androidapilevels.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import it.marcozanetti.androidapilevels.R
import it.marcozanetti.androidapilevels.apilevelslist.model.SingleAPILevel
import it.marcozanetti.androidapilevels.apilevelslist.viewmodel.StatusFilter
import it.marcozanetti.androidapilevels.ui.theme.AndroidAPILevelsTheme

/** Test tag of the list; used by the baseline profile / benchmark journeys. */
const val API_LIST_TAG = "api_list"

@Composable
fun ApiLevelsListScreen(
    items: List<SingleAPILevel>,
    statusFilter: StatusFilter,
    onStatusFilterChange: (StatusFilter) -> Unit,
    modifier: Modifier = Modifier,
    currentApiLevel: Int = -1,
    listState: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onItemClick: (SingleAPILevel) -> Unit = {}
) {
    // One column on phones, two or more on tablets / unfolded foldables.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "filters", span = { GridItemSpan(maxLineSpan) }, contentType = "filters") {
            StatusFilterRow(selected = statusFilter, onSelected = onStatusFilterChange)
        }
        if (items.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.no_results),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(items, key = { it.apiLevelStart }, contentType = { "api_level" }) { item ->
            val isCurrent = item.apiLevelStart % 1 == 0f && item.apiLevelStart.toInt() == currentApiLevel
            ApiLevelItem(
                item = item,
                onClick = { onItemClick(item) },
                isCurrentLevel = isCurrent,
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun StatusFilterRow(selected: StatusFilter, onSelected: (StatusFilter) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelected(filter) },
                modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                label = {
                    Text(
                        text = stringResource(
                            id = when (filter) {
                                StatusFilter.ALL -> R.string.filter_all
                                StatusFilter.SUPPORTED -> R.string.filter_supported
                                StatusFilter.UNSUPPORTED -> R.string.filter_unsupported
                            }
                        )
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true, name = "ApiLevelsListScreen")
@Composable
private fun ApiLevelsListScreenPreview() {
    val items = listOf(
        SingleAPILevel("Pie", "9", "August 6, 2018", true, 28f, 28f, 0),
        SingleAPILevel("Oreo", "8.0", "August 21, 2017", false, 26f, 26f, 0),
        SingleAPILevel("Nougat", "7.0", "August 22, 2016", false, 24f, 24f, 0)
    )
    AndroidAPILevelsTheme(dynamicColor = false) {
        ApiLevelsListScreen(
            items = items,
            statusFilter = StatusFilter.ALL,
            onStatusFilterChange = {},
            currentApiLevel = 26
        )
    }
}
