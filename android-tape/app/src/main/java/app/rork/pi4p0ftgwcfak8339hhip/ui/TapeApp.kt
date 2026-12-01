package app.rork.pi4p0ftgwcfak8339hhip.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rork.pi4p0ftgwcfak8339hhip.PlayerViewModel
import app.rork.pi4p0ftgwcfak8339hhip.playback.NowPlaying
import app.rork.pi4p0ftgwcfak8339hhip.ui.components.AlbumArt
import app.rork.pi4p0ftgwcfak8339hhip.ui.screens.LibraryScreen
import app.rork.pi4p0ftgwcfak8339hhip.ui.screens.NowPlayingScreen
import app.rork.pi4p0ftgwcfak8339hhip.ui.theme.Amber
import app.rork.pi4p0ftgwcfak8339hhip.ui.theme.Charcoal
import app.rork.pi4p0ftgwcfak8339hhip.ui.theme.Muted
import app.rork.pi4p0ftgwcfak8339hhip.ui.theme.SurfaceHigh

private fun hasAudioPermission(context: Context): Boolean {
    val permission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

private fun audioPermissions(): Array<String> = if (Build.VERSION.SDK_INT >= 33) {
    arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
} else {
    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

@Composable
fun TapeApp(viewModel: PlayerViewModel) {
    val context = LocalContext.current
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val nowPlaying by viewModel.connection.nowPlaying.collectAsStateWithLifecycle()
    val isPlaying by viewModel.connection.isPlaying.collectAsStateWithLifecycle()
    val positionMs by viewModel.connection.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.connection.durationMs.collectAsStateWithLifecycle()
    val shuffleEnabled by viewModel.connection.shuffleEnabled.collectAsStateWithLifecycle()
    val repeatMode by viewModel.connection.repeatMode.collectAsStateWithLifecycle()

    var hasPermission by remember { mutableStateOf(hasAudioPermission(context)) }
    var nowPlayingOpen by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        hasPermission = hasAudioPermission(context)
        if (hasPermission) viewModel.load()
    }

    LaunchedEffect(Unit) {
        if (hasPermission) viewModel.load() else permissionLauncher.launch(audioPermissions())
    }

    BackHandler(enabled = nowPlayingOpen) { nowPlayingOpen = false }

    Box(
        Modifier
            .fillMaxSize()
            .background(Charcoal),
    ) {
        when {
            !hasPermission -> PermissionGate(
                onAllow = { permissionLauncher.launch(audioPermissions()) },
            )
            tracks.isEmpty() -> EmptyLibrary()
            else -> LibraryScreen(
                tracks = tracks,
                currentTrackId = nowPlaying?.mediaId?.toLongOrNull(),
                onPlayQueue = { queue, index -> viewModel.play(queue, index) },
            )
        }

        AnimatedVisibility(
            visible = nowPlaying != null && !nowPlayingOpen,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            nowPlaying?.let { np ->
                MiniPlayer(
                    nowPlaying = np,
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    onToggle = viewModel.connection::togglePlayPause,
                    onOpen = { nowPlayingOpen = true },
                )
            }
        }

        AnimatedVisibility(
            visible = nowPlayingOpen && nowPlaying != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            nowPlaying?.let { np ->
                NowPlayingScreen(
                    nowPlaying = np,
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    shuffleEnabled = shuffleEnabled,
                    repeatMode = repeatMode,
                    onToggle = viewModel.connection::togglePlayPause,
                    onNext = viewModel.connection::next,
                    onPrevious = viewModel.connection::previous,
                    onSeek = viewModel.connection::seekTo,
                    onShuffle = viewModel.connection::setShuffle,
                    onCycleRepeat = viewModel.connection::cycleRepeatMode,
                    onClose = { nowPlayingOpen = false },
                )
            }
        }
    }
}

@Composable
private fun PermissionGate(onAllow: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Amber,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "Your music, no wires",
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Tape plays the songs already stored\non your phone — fully offline.",
            fontSize = 14.sp,
            color = Muted,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(28.dp))
        FilledIconButton(
            onClick = onAllow,
            shape = RoundedCornerShape(16.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = Amber,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.size(width = 180.dp, height = 52.dp),
        ) {
            Text("Allow access", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EmptyLibrary() {
    Column(
        Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "No music found on this device",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Copy a few songs over and pull to restart the app.",
            fontSize = 13.sp,
            color = Muted,
        )
    }
}

@Composable
private fun MiniPlayer(
    nowPlaying: NowPlaying,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
) {
    Column(
        Modifier
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceHigh)
            .clickable(onClick = onOpen),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            AlbumArt(uri = nowPlaying.artworkUri, size = 44.dp, cornerRadius = 12.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    nowPlaying.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    nowPlaying.artist,
                    fontSize = 12.sp,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilledIconButton(
                onClick = onToggle,
                shape = RoundedCornerShape(50),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Amber,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.size(42.dp),
            ) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                )
            }
        }
        val fraction = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
        val animatedFraction by animateFloatAsState(
            targetValue = fraction,
            animationSpec = tween(200, easing = LinearEasing),
            label = "miniProgress",
        )
        LinearProgressIndicator(
            progress = { animatedFraction },
            color = Amber,
            trackColor = Color(0xFF39332B),
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
        )
    }
}
