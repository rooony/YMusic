package com.example.musicplayer

/**
 * 用户歌单。歌单通过 [PlaylistManager] 以 JSON 形式保存在
 * SharedPreferences 中，只保存歌曲 ID 列表。
 *
 * @property name 歌单名称（唯一标识）
 * @property songs 歌单内的歌曲 ID 列表，按加入顺序排列
 */
data class Playlist(
    val name: String,
    val songs: List<Long>
)
