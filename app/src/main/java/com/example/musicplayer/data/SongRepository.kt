package com.example.musicplayer.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 数据仓库：封装歌曲扫描（MediaStore）与收藏 / 最近播放 / 排除目录
 * 的 Room 读写，是 ViewModel 访问数据的唯一入口。
 *
 * @property context 上下文
 * @property database Room 数据库实例
 */
class SongRepository(
    private val context: Context,
    private val database: SongDatabase
) {
    /** 收藏表 DAO。 */
    private val favoriteDao = database.favoriteSongDao()

    /** 最近播放表 DAO。 */
    private val recentDao = database.recentSongDao()

    /** 排除目录表 DAO。 */
    private val excludedFolderDao = database.excludedFolderDao()

    /**
     * 扫描系统媒体库并返回全部歌曲（已排除排除目录下的歌曲）。
     * 结果不做持久化，仅由调用方在当前会话中保存在内存里。
     *
     * 附带的清理逻辑：
     * 1. 数据库中已不再包含任何音乐的排除目录会被移除；
     * 2. 默认排除目录（Android、Download）只在确实包含音乐时才排除。
     */
    suspend fun scanSongs(): List<Song> = withContext(Dispatchers.IO) {
        // 先完整读取一次未过滤的曲库，以便判断哪些目录真正包含音乐。
        val allSongs = readLocalSongs(emptyList())

        // 移除已不包含任何音乐的排除目录。
        val existing = getExcludedFolders()
        val keptExcluded = existing.filter { folder ->
            allSongs.any { song -> isInExcludedFolder(song.path, listOf(folder)) }
        }.toMutableList()
        for (folder in existing) {
            if (folder !in keptExcluded) {
                excludedFolderDao.removeFolder(normalizePath(folder))
            }
        }

        // 默认目录只在确实包含音乐时才被排除。
        for (dir in getDefaultExcludedFolders()) {
            val alreadyExcluded = keptExcluded.any { normalizePath(it) == normalizePath(dir) }
            if (!alreadyExcluded && allSongs.any { song -> isInExcludedFolder(song.path, listOf(dir)) }) {
                excludedFolderDao.addFolder(ExcludedFolder(normalizePath(dir)))
                keptExcluded.add(dir)
            }
        }

        allSongs.filter { song -> !isInExcludedFolder(song.path, keptExcluded) }
    }

    /** 新增一个排除目录（归一化路径后入库）。 */
    suspend fun addExcludedFolder(path: String) {
        val clean = normalizePath(path)
        if (clean.isNotBlank()) {
            excludedFolderDao.addFolder(ExcludedFolder(clean))
        }
    }

    /** 移除一个排除目录（重新纳入扫描）。 */
    suspend fun removeExcludedFolder(path: String) {
        excludedFolderDao.removeFolder(normalizePath(path))
    }

    /** 返回当前所有排除目录的路径列表。 */
    suspend fun getExcludedFolders(): List<String> {
        return excludedFolderDao.getFolders().map { it.path }
    }

    /**
     * 返回默认排除目录（系统公共存储下噪声较多的目录）。
     * 目前为 Android（应用私有数据）与 Download（下载目录）。
     */
    suspend fun getDefaultExcludedFolders(): List<String> {
        val root = "/storage/emulated/0"
        return listOf(
            "$root/Android",
            "$root/Download"
        )
    }

    /** 收藏 / 取消收藏指定歌曲（按当前状态取反）。 */
    suspend fun toggleFavorite(songId: Long) {
        val isFavorite = favoriteDao.isFavorite(songId)
        if (isFavorite) {
            favoriteDao.removeFavorite(songId)
        } else {
            favoriteDao.insertFavorite(FavoriteSong(songId))
        }
    }

    /** 判断指定歌曲是否已收藏。 */
    suspend fun isFavorite(songId: Long): Boolean {
        return favoriteDao.isFavorite(songId)
    }

    /** 返回所有已收藏歌曲的 ID 列表。 */
    suspend fun getFavoriteSongIds(): List<Long> {
        return favoriteDao.getFavoriteIds()
    }

    /** 清空所有收藏。 */
    suspend fun clearFavorites() {
        favoriteDao.clearFavorites()
    }

    /** 记录一次最近播放（写入歌曲 ID 与标题、歌手快照）。 */
    suspend fun addRecentPlay(song: Song) {
        recentDao.insertRecent(
            RecentSong(
                songId = song.id,
                title = song.title,
                artist = song.artist
            )
        )
    }

    /** 返回最近播放记录（最多 20 条，按时间倒序）。 */
    suspend fun getRecentSongs(): List<RecentSong> {
        return recentDao.getRecentSongs()
    }

    /**
     * 从 MediaStore 读取全部音频（IS_MUSIC 标记），过滤掉
     * [excludedFolders] 中的目录，并按「标题 → 歌手 → ID」排序，
     * 与旧版数据库的排序保持一致。
     */
    private fun readLocalSongs(excludedFolders: List<String>): List<Song> {
        val result = mutableListOf<Song>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val cursor = context.contentResolver.query(
            uri,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.DEFAULT_SORT_ORDER} ASC"
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val title = it.getString(titleColumn) ?: "Unknown"
                val artist = it.getString(artistColumn) ?: "Unknown Artist"
                val album = it.getString(albumColumn) ?: "Unknown Album"
                val duration = it.getLong(durationColumn)
                val path = it.getString(dataColumn) ?: ""

                if (isInExcludedFolder(path, excludedFolders)) {
                    continue
                }

                val songUri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                result.add(
                    Song(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        uri = songUri.toString(),
                        path = path
                    )
                )
            }
        }

        // 旧版数据库返回的列表按标题排序；保持相同的排序，
        // 切换到 MediaStore 后界面观感不变。
        return result.sortedWith(compareBy({ it.title }, { it.artist }, { it.id }))
    }

    /** 判断歌曲路径是否位于任一排除目录（前缀匹配，忽略大小写）。 */
    private fun isInExcludedFolder(songPath: String, excludedFolders: List<String>): Boolean {
        if (songPath.isBlank()) return false
        val normalizedSongPath = normalizePath(songPath)
        return excludedFolders.any { excluded ->
            val normalizedExcluded = normalizePath(excluded)
            normalizedSongPath.startsWith(normalizedExcluded, ignoreCase = true)
        }
    }

    /** 路径归一化：反斜杠转正斜杠、去首尾空白、去尾部斜杠。 */
    private fun normalizePath(path: String): String {
        return path.replace("\\", "/").trim().trimEnd('/')
    }
}
