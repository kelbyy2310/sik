package app.rork.pi4p0ftgwcfak8339hhip.playback

import android.content.ComponentName
import android.content.Context
import com.google.common.util.concurrent.ListenableFuture
import androidx.media3.common.MediaMetadata
import java.util.concurrent.ExecutionException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.core.content.ContextCompat
import app.rork.pi4p0ftgwcfak8339hhip.data.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel

data class NowPlaying(
    val mediaId: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUri: String?,
)

/**
 * Owns the app's [MediaController] and exposes playback state as flows the UI can collect.
 * Playback itself lives in [MusicService], so music keeps playing with the app in background.
 */
class PlayerConnection(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var positionJob: Job? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val _nowPlaying = MutableStateFlow<NowPlaying?>(null)
    val nowPlaying: StateFlow<NowPlaying?> = _nowPlaying

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode

    private val playerListener = object : Player.Listener {
        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            publishMetadata(mediaMetadata)
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
            if (isPlaying) startPositionUpdates() else stopPositionUpdates()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            refreshTimes()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _shuffleEnabled.value = shuffleModeEnabled
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _repeatMode.value = repeatMode
        }
    }

    init {
        val token = SessionToken(context, ComponentName(context, MusicService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    controller = future.get().also { c ->
                        c.addListener(playerListener)
                        publishMetadata(c.mediaMetadata)
                        _isPlaying.value = c.isPlaying
                        _shuffleEnabled.value = c.shuffleModeEnabled
                        _repeatMode.value = c.repeatMode
                        refreshTimes()
                    }
                } catch (_: ExecutionException) {
                    // Service failed to start; playback controls stay inert.
                } catch (_: InterruptedException) {
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    fun playQueue(tracks: List<Track>, startIndex: Int) {
        val c = controller ?: return
        c.setMediaItems(tracks.map { it.toMediaItem() }, startIndex, 0L)
        c.prepare()
        c.play()
    }

    fun togglePlayPause() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun next() {
        controller?.seekToNext()
    }

    fun previous() {
        val c = controller ?: return
        if (c.currentPosition > 3000) c.seekTo(0) else c.seekToPrevious()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        _positionMs.value = positionMs
    }

    fun setShuffle(enabled: Boolean) {
        controller?.shuffleModeEnabled = enabled
    }

    fun cycleRepeatMode() {
        val c = controller ?: return
        c.repeatMode = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    private fun publishMetadata(metadata: MediaMetadata) {
        if (metadata.title == null && metadata.artist == null) return
        val c = controller
        _nowPlaying.value = NowPlaying(
            mediaId = c?.currentMediaItem?.mediaId ?: "",
            title = metadata.title?.toString() ?: "Unknown title",
            artist = metadata.artist?.toString() ?: "Unknown artist",
            album = metadata.albumTitle?.toString() ?: "",
            artworkUri = metadata.artworkUri?.toString(),
        )
    }

    private fun refreshTimes() {
        val c = controller ?: return
        _positionMs.value = c.currentPosition.coerceAtLeast(0)
        _durationMs.value = if (c.duration != androidx.media3.common.C.TIME_UNSET) c.duration.coerceAtLeast(0) else 0
    }

    private fun startPositionUpdates() {
        positionJob?.cancel()
        positionJob = scope.launch {
            while (isActive) {
                refreshTimes()
                delay(200)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionJob?.cancel()
        positionJob = null
    }

    fun release() {
        stopPositionUpdates()
        scope.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
    }
}
