package com.example.musicplayer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import com.example.musicplayer.data.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * 为歌曲列表加载小尺寸、降采样后的专辑封面。
 *
 * 在后台线程读取媒体文件，并用信号量限制并发，避免长列表
 * 一次性创建成百上千个 MediaMetadataRetriever 实例。
 */
object AlbumArtLoader {

    /** LRU 缓存最多缓存的封面数量。 */
    private const val MAX_CACHE_ENTRIES = 48

    /** 按 song.id 缓存已解码的封面位图。 */
    private val cache = object : LruCache<Long, Bitmap>(MAX_CACHE_ENTRIES) {
        override fun sizeOf(key: Long, value: Bitmap): Int = 1
    }

    /** 限制同时读取封面的并发数（最多 3 个）。 */
    private val semaphore = Semaphore(3)

    /**
     * 加载指定歌曲的专辑封面（先查缓存）。
     *
     * @param targetSizePx 目标边长（像素），解码时会降采样到接近该尺寸
     * @return 封面位图；歌曲没有封面时返回 null
     */
    suspend fun load(context: Context, song: Song, targetSizePx: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            cache.get(song.id)?.let { return@withContext it }

            semaphore.withPermit {
                cache.get(song.id)?.let { return@withPermit it }
                decode(song, context, targetSizePx)?.also { cache.put(song.id, it) }
            }
        }

    /** 读取原始封面字节并按目标尺寸解码。 */
    private fun decode(song: Song, context: Context, targetSizePx: Int): Bitmap? {
        val data = readArtworkBytes(song, context) ?: return null
        return decodeSampled(data, targetSizePx)
    }

    /**
     * 读取封面原始字节：优先从 [Song.albumArtUri] 读取；
     * 失败或为空时回退读取音频文件内嵌的封面图（embeddedPicture）。
     */
    private fun readArtworkBytes(song: Song, context: Context): ByteArray? {
        val artworkUri = song.albumArtUri
        if (!artworkUri.isNullOrBlank()) {
            try {
                val bytes = context.contentResolver
                    .openInputStream(Uri.parse(artworkUri))
                    ?.use { it.readBytes() }
                if (bytes != null) return bytes
            } catch (_: Exception) {
                // 读取失败，走下方内嵌封面回退逻辑。
            }
        }

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(song.uri))
            retriever.embeddedPicture
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * 按目标尺寸对原始字节做降采样解码：先探测图片边界，
     * 计算合适的 inSampleSize，再用 RGB_565（无透明通道，
     * 内存减半）解码出缩略图。
     */
    private fun decodeSampled(data: ByteArray, targetSizePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / (sampleSize * 2) >= targetSizePx &&
            bounds.outHeight / (sampleSize * 2) >= targetSizePx
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeByteArray(data, 0, data.size, options)
    }
}
