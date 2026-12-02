package com.example.musicplayer

import com.example.musicplayer.data.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Bitrate and file type of a song, shown in the now-playing card.
 * [bitrateKbps] is null when it could not be derived.
 */
data class AudioMeta(
    val format: String,
    val bitrateKbps: Int? = null
)

/**
 * Loads [AudioMeta] for a song on a background thread.
 *
 * The bitrate is the average bitrate derived from the file size and the
 * MediaStore duration (works on all API levels and is closer to reality for
 * VBR files than a nominal header value); the type is the file extension.
 */
object AudioMetaLoader {

    suspend fun load(song: Song): AudioMeta? = withContext(Dispatchers.IO) {
        val extension = song.path.substringAfterLast('.', "").uppercase(Locale.ROOT)
        if (extension.isEmpty()) return@withContext null

        val sizeBytes = File(song.path).length()
        val bitrateKbps = if (sizeBytes > 0L && song.duration > 0L) {
            (sizeBytes * 8L / 1000L / (song.duration / 1000L)).toInt()
        } else {
            null
        }
        AudioMeta(format = extension, bitrateKbps = bitrateKbps)
    }
}
