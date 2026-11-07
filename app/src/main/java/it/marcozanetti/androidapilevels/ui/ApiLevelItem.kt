package it.marcozanetti.androidapilevels.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import it.marcozanetti.androidapilevels.R
import it.marcozanetti.androidapilevels.apilevelslist.model.SingleAPILevel
import it.marcozanetti.androidapilevels.ui.theme.AndroidAPILevelsTheme

@Composable
fun ApiLevelItem(
    item: SingleAPILevel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCurrentLevel: Boolean = false
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentLevel) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            contentColor = if (isCurrentLevel) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("api_item")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VersionLogo(item = item, size = 56.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.displayName(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(id = R.string.item_info, item.versionNumber, item.getApiText()),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (item.releaseDate.isNotEmpty()) {
                    Text(
                        text = item.releaseDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCurrentLevel) 0.9f else 1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(supported = item.supported)
                    if (isCurrentLevel) {
                        Pill(
                            text = stringResource(id = R.string.this_device),
                            container = MaterialTheme.colorScheme.primary,
                            content = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

/** Round logo for an Android version; falls back to the version number when no logo exists. */
@Composable
fun VersionLogo(item: SingleAPILevel, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        if (item.logoResourceId != 0) {
            Image(
                painter = painterResource(id = item.logoResourceId),
                contentDescription = null,
                modifier = Modifier.size(size * 0.72f),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                text = item.versionNumber.takeIf { it.isNotEmpty() } ?: "?",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(supported: Boolean, modifier: Modifier = Modifier) {
    if (supported) {
        Pill(
            text = stringResource(id = R.string.status_supported),
            container = MaterialTheme.colorScheme.secondaryContainer,
            content = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = modifier
        )
    } else {
        Pill(
            text = stringResource(id = R.string.status_no_updates),
            container = MaterialTheme.colorScheme.surfaceContainerHighest,
            content = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
    }
}

@Composable
private fun Pill(
    text: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(shape = CircleShape, color = container, contentColor = content, modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

/** "Codename - Letter" when the platform letter is known, otherwise just the codename. */
fun SingleAPILevel.displayName(): String =
    getApiLetter()?.let { "$codeName - $it" } ?: codeName

@Preview(showBackground = true, name = "ApiLevelItem")
@Composable
private fun ApiLevelItemPreview() {
    AndroidAPILevelsTheme(dynamicColor = false) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ApiLevelItem(
                item = SingleAPILevel("Pie", "9", "August 6, 2018", true, 28f, 28f, 0),
                onClick = {},
                isCurrentLevel = true
            )
            ApiLevelItem(
                item = SingleAPILevel("KitKat", "4.4", "October 31, 2013", false, 19f, 19f, 0),
                onClick = {}
            )
        }
    }
}
