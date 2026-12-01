package app.rork.pi4p0ftgwcfak8339hhip.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val uri: String,
    val albumArtPath: String? = null,
) {
    /** Embedded cover art indexed by MediaScanner when available, else the album-art content URI. */
    val artUri: String
        get() = albumArtPath
            ?: ContentUris.withAppendedId("content://media/external/audio/albumart".toUri(), albumId).toString()

    fun toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .setArtworkUri(artUri.toUri())
                .build()
        )
        .build()

    companion object {
        fun formatDuration(ms: Long): String {
            if (ms <= 0) return "0:00"
            val totalSeconds = ms / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return "$minutes:${seconds.toString().padStart(2, '0')}"
        }
    }
}

class MusicRepository(private val context: Context) {

    /**
     * Cover art per album, extracted by MediaScanner from the files' embedded artwork
     * (FLAC, MP3, M4A and friends all carry embedded covers). Keyed by album id.
     */
    private fun loadAlbumArt(): Map<Long, String> {
        val art = mutableMapOf<Long, String>()
        context.contentResolver.query(
            MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Audio.Albums._ID, MediaStore.Audio.Albums.ALBUM_ART),
            null,
            null,
            null,
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums._ID)
            val artCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums.ALBUM_ART)
            while (cursor.moveToNext()) {
                val path = cursor.getString(artCol)
                if (!path.isNullOrBlank()) art[cursor.getLong(idCol)] = path
            }
        }
        return art
    }

    fun loadTracks(): List<Track> {
        val tracks = mutableListOf<Track>()
        val albumArt = loadAlbumArt()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
        )
        // IS_MUSIC misses some formats (FLAC among them on some devices); any audio/* mime counts.
        val selection =
            "(${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE 'audio/%') " +
                "AND ${MediaStore.Audio.Media.DURATION} >= 30000"

        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (cursor.moveToNext()) {
                val title = cursor.getString(titleCol) ?: "Unknown title"
                val artist = cursor.getString(artistCol).takeUnless { it.isNullOrBlank() || it == MediaStore.UNKNOWN_STRING }
                    ?: "Unknown artist"
                val album = cursor.getString(albumCol).takeUnless { it.isNullOrBlank() || it == MediaStore.UNKNOWN_STRING }
                    ?: "Unknown album"
                val albumId = cursor.getLong(albumIdCol)
                tracks += Track(
                    id = cursor.getLong(idCol),
                    title = title,
                    artist = artist,
                    album = album,
                    albumId = albumId,
                    durationMs = cursor.getLong(durationCol),
                    uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        cursor.getLong(idCol),
                    ).toString(),
                    albumArtPath = albumArt[albumId],
                )
            }
        }
        return tracks
    }
}
