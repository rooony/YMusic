package com.example.musicplayer

import com.example.musicplayer.data.Song

/**
 * 专辑聚合信息，用于「专辑」标签页的列表展示。
 *
 * @property name 专辑名
 * @property artist 该专辑的歌手（取专辑内第一首歌的歌手）
 * @property count 专辑内的歌曲数量
 * @property coverSong 用于加载专辑封面的代表歌曲（专辑内第一首歌）
 */
data class AlbumInfo(
    val name: String,
    val artist: String,
    val count: Int,
    val coverSong: Song
)
