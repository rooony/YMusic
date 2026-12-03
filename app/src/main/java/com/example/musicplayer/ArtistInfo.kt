package com.example.musicplayer

/**
 * 歌手聚合信息，用于「歌手」标签页的列表展示。
 *
 * @property name 歌手名
 * @property count 该歌手的歌曲数量
 */
data class ArtistInfo(
    val name: String,
    val count: Int
)
