package com.example.musicplayer

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 歌单持久化管理器：把歌单列表以 JSON 形式
 * 存入 SharedPreferences（`ymusic_playlists`）。
 *
 * @property context 上下文
 */
class PlaylistManager(private val context: Context) {
    /** 歌单所在的 SharedPreferences 文件。 */
    private val prefs = context.getSharedPreferences("ymusic_playlists", Context.MODE_PRIVATE)

    /**
     * 序列化并保存歌单列表，覆盖旧数据。
     */
    fun savePlaylists(playlists: List<Playlist>) {
        val json = Gson().toJson(playlists)
        prefs.edit().putString("playlists", json).apply()
    }

    /**
     * 读取已保存的歌单列表；从未保存过则返回空列表。
     */
    fun loadPlaylists(): List<Playlist> {
        val json = prefs.getString("playlists", null) ?: return emptyList()
        val type = object : TypeToken<List<Playlist>>() {}.type
        return Gson().fromJson(json, type)
    }
}
