package com.bruce.alp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.bruce.alp.R
import androidx.compose.ui.res.stringResource

/**
 * Grid 3 kolom berisi placeholder post. Sengaja bukan LazyVerticalGrid
 * supaya aman dipakai di dalam LazyColumn tanpa nested scroll.
 */
@Composable
fun PostGrid(
    postCount: Int,
    modifier: Modifier = Modifier,
    maxItems: Int = 9,
) {
    val visibleCount = postCount.coerceIn(0, maxItems)

    if (visibleCount == 0) {
        EmptyPostGrid(modifier = modifier)
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        (0 until visibleCount).chunked(3).forEach { rowIndexes ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { columnIndex ->
                    val itemIndex = rowIndexes.getOrNull(columnIndex)
                    if (itemIndex != null) {
                        PostPlaceholderTile(
                            index = itemIndex,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PostPlaceholderTile(
    index: Int,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val brush = when (index % 3) {
        0 -> Brush.linearGradient(
            listOf(colorScheme.surfaceVariant, colorScheme.primary.copy(alpha = 0.38f)),
        )
        1 -> Brush.linearGradient(
            listOf(colorScheme.surfaceVariant, colorScheme.secondary.copy(alpha = 0.34f)),
        )
        else -> Brush.linearGradient(
            listOf(colorScheme.primaryContainer, colorScheme.surfaceVariant),
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(brush),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.FitnessCenter,
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        )
    }
}

@Composable
private fun EmptyPostGrid(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Filled.PhotoLibrary,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.empty_posts),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.empty_posts_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
