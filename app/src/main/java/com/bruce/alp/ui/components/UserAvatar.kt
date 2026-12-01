package com.bruce.alp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bruce.alp.R

/**
 * Avatar dengan fallback inisial. Kalau [photoUrl] kosong atau gagal dimuat,
 * inisial username tetap terlihat di belakang gambar.
 */
@Composable
fun UserAvatar(
    photoUrl: String?,
    username: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    borderWidth: Dp = 3.dp,
    borderColor: Color = MaterialTheme.colorScheme.surface,
) {
    val initials = remember(username) {
        username.filter { it.isLetterOrDigit() }.take(2).uppercase().ifBlank { "?" }
    }

    Box(
        modifier = modifier
            .size(size)
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .padding(borderWidth)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = (size.value * 0.3f).sp,
            fontWeight = FontWeight.Bold,
        )
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = stringResource(R.string.cd_profile_photo, username),
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}
