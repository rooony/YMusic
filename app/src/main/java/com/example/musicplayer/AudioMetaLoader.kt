package com.example.musicplayer

import android.media.MediaExtractor
import android.media.MediaFormat
import com.example.musicplayer.data.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * 歌曲的音频元数据（文件类型、码率、采样率与文件大小），显示在正在播放卡片上。
 *
 * @property format 文件类型（大写的文件扩展名，如 "MP3"）
 * @property bitrateKbps 平均码率（kbps）；无法推算时为 null
 * @property sampleRateHz 采样率（Hz）；无法读取时为 null
 * @property sizeBytes 文件大小（字节）；文件不可读时为 null
 */
data class AudioMeta(
    val format: String,
    val bitrateKbps: Int? = null,
    val sampleRateHz: Int? = null,
    val sizeBytes: Long? = null
)

/**
 * 在后台线程加载歌曲的 [AudioMeta]。
 *
 * 码率由文件大小和 MediaStore 时长推算的平均值（各 API 版本均可用，
 * 对 VBR 文件比标称头信息更接近真实值）；类型即文件扩展名。
 */
object AudioMetaLoader {

    /**
     * 加载指定歌曲的音频元数据。
     *
     * @return 没有（可识别的）扩展名时返回 null
     */
    suspend fun load(song: Song): AudioMeta? = withContext(Dispatchers.IO) {
        val extension = song.path.substringAfterLast('.', "").uppercase(Locale.ROOT)
        if (extension.isEmpty()) return@withContext null

        val sizeBytes = File(song.path).length()
        val bitrateKbps = if (sizeBytes > 0L && song.duration > 0L) {
            (sizeBytes * 8L / 1000L / (song.duration / 1000L)).toInt()
        } else {
            null
        }
        AudioMeta(
            format = extension,
            bitrateKbps = bitrateKbps,
            sampleRateHz = readSampleRate(song.path),
            sizeBytes = sizeBytes.takeIf { it > 0L }
        )
    }

    /**
     * 通过 [MediaExtractor] 读取音频采样率（Hz）。
     *
     * @return 无法读取（如格式不支持或采样率缺失）时返回 null
     */
    private fun readSampleRate(path: String): Int? {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(path)
            val audioTrack = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: return null
            val format = extractor.getTrackFormat(audioTrack)
            return if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE).takeIf { it > 0 }
            } else {
                null
            }
        } catch (e: Exception) {
            return null
        } finally {
            extractor.release()
        }
    }
}
