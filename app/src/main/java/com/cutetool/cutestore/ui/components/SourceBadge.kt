package com.cutetool.cutestore.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cutetool.cutestore.data.model.CatalogSources

@Composable
fun SourceBadge(
    source: String,
    modifier: Modifier = Modifier
) {
    val (background, foreground) = when (source) {
        CatalogSources.RUSTORE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        CatalogSources.FDROID -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        CatalogSources.CUTETOOL -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(7.dp),
        color = background,
        contentColor = foreground
    ) {
        Text(
            text = source,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = foreground
        )
    }
}

@Composable
fun SourceDot(source: String): Color = when (source) {
    CatalogSources.RUSTORE -> MaterialTheme.colorScheme.primary
    CatalogSources.FDROID -> MaterialTheme.colorScheme.tertiary
    CatalogSources.CUTETOOL -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.outline
}
