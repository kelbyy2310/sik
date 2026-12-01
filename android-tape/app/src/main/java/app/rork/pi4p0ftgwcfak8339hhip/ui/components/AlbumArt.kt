package app.rork.pi4p0ftgwcfak8339hhip.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlin.math.abs

private val ArtFallbacks = listOf(
    Color(0xFF57452F),
    Color(0xFF4C4237),
    Color(0xFF54423A),
    Color(0xFF414C3A),
    Color(0xFF5A4A2C),
    Color(0xFF3C4A4A),
)

private fun fallbackColor(seed: String?): Color {
    if (seed.isNullOrEmpty()) return ArtFallbacks[0]
    return ArtFallbacks[abs(seed.hashCode()) % ArtFallbacks.size]
}

@Composable
fun AlbumArt(uri: String?, size: Dp, cornerRadius: Dp, modifier: Modifier = Modifier) {
    val fallback = remember(uri) { fallbackColor(uri) }
    val context = LocalContext.current
    val request = remember(uri) {
        ImageRequest.Builder(context).data(uri).crossfade(180).build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius)),
    ) {
        when (painter.state) {
            is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
            else -> Box(
                Modifier
                    .fillMaxSize()
                    .background(fallback),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = fallback.copy(red = fallback.red + 0.25f, green = fallback.green + 0.22f, blue = fallback.blue + 0.15f),
                )
            }
        }
    }
}

@Composable
fun AlbumArtLarge(uri: String?, cornerRadius: Dp, modifier: Modifier = Modifier) {
    val fallback = remember(uri) { fallbackColor(uri) }
    val context = LocalContext.current
    val request = remember(uri) {
        ImageRequest.Builder(context).data(uri).crossfade(250).build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = "Album artwork",
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
    ) {
        when (painter.state) {
            is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
            else -> Box(
                Modifier
                    .fillMaxSize()
                    .background(fallback, RectangleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFFF0A030).copy(alpha = 0.7f),
                )
            }
        }
    }
}
