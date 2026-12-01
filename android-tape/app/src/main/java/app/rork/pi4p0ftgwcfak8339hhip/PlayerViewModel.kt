package app.rork.pi4p0ftgwcfak8339hhip

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.rork.pi4p0ftgwcfak8339hhip.data.MusicRepository
import app.rork.pi4p0ftgwcfak8339hhip.data.Track
import app.rork.pi4p0ftgwcfak8339hhip.playback.PlayerConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = MusicRepository(app)
    val connection = PlayerConnection(app)

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    fun load() {
        if (_loaded.value) return
        _loaded.value = true
        viewModelScope.launch(Dispatchers.IO) {
            _tracks.value = repository.loadTracks()
        }
    }

    fun play(tracks: List<Track>, startIndex: Int) {
        connection.playQueue(tracks, startIndex)
    }

    override fun onCleared() {
        connection.release()
    }
}
