package com.example.musicplayer

import android.content.Context

/**
 * 播放状态持久化管理器：把上次播放的歌曲、进度、播放队列和播放模式
 * 存入 SharedPreferences（`ymusic_state`），供下次启动时恢复。
 *
 * @property context 上下文
 */
class LocalStateManager(context: Context) {
    /** 播放状态所在的 SharedPreferences 文件。 */
    private val prefs = context.getSharedPreferences("ymusic_state", Context.MODE_PRIVATE)

    /** 保存上次播放的歌曲 ID。 */
    fun saveLastSongId(songId: Long) {
        prefs.edit().putLong("last_song_id", songId).apply()
    }

    /** 读取上次播放的歌曲 ID；从未保存过返回 -1。 */
    fun getLastSongId(): Long = prefs.getLong("last_song_id", -1L)

    /** 保存上次播放的进度（毫秒）。 */
    fun saveLastPosition(ms: Long) {
        prefs.edit().putLong("last_position_ms", ms).apply()
    }

    /** 读取上次播放的进度（毫秒）；默认 0。 */
    fun getLastPosition(): Long = prefs.getLong("last_position_ms", 0L)

    /** 保存播放队列的歌曲 ID 列表（逗号分隔存储）。 */
    fun saveQueue(songIds: List<Long>) {
        prefs.edit().putString("queue_song_ids", songIds.joinToString(",")).apply()
    }

    /** 读取播放队列的歌曲 ID 列表；解析失败的条目会被跳过。 */
    fun getQueueSongIds(): List<Long> {
        val raw = prefs.getString("queue_song_ids", null) ?: return emptyList()
        return raw.split(',').mapNotNull { it.toLongOrNull() }
    }

    /** 保存播放模式（按枚举名存储）。 */
    fun savePlayMode(mode: PlayMode) {
        prefs.edit().putString("play_mode", mode.name).apply()
    }

    /** 读取播放模式；值非法时回退到列表循环。 */
    fun getPlayMode(): PlayMode {
        val raw = prefs.getString("play_mode", PlayMode.LIST_LOOP.name)
        return try {
            PlayMode.valueOf(raw ?: PlayMode.LIST_LOOP.name)
        } catch (_: Exception) {
            PlayMode.LIST_LOOP
        }
    }
}
