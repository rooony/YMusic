package com.example.musicplayer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * 专辑封面管理器：从音频文件提取内嵌封面位图，
 * 并可把位图以 PNG 缓存到磁盘（cacheDir/album_art）。
 *
 * @property context 上下文
 */
class AlbumArtManager(private val context: Context) {

    /**
     * 读取音频文件内嵌的封面图（embeddedPicture）并解码为位图。
     *
     * @return 封面位图；文件无法读取或没有内嵌封面时返回 null
     */
    fun getAlbumArtBitmap(uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val embedded = retriever.embeddedPicture
            if (embedded != null) {
                BitmapFactory.decodeByteArray(embedded, 0, embedded.size)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * 把位图以 PNG 格式缓存到磁盘（cacheDir/album_art/[fileName]），
     * 目录不存在时自动创建。
     */
    fun cacheBitmap(fileName: String, bitmap: Bitmap) {
        val dir = File(context.cacheDir, "album_art")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }
}
