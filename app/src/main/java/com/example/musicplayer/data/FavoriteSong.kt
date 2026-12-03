package com.example.musicplayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 收藏的歌曲。存放在 Room 表 `favorite_songs` 中，
 * 只保存歌曲 ID，歌曲详情每次从媒体库重新扫描获得。
 *
 * @property songId 收藏歌曲的 MediaStore ID
 */
@Entity(tableName = "favorite_songs")
data class FavoriteSong(
    @PrimaryKey val songId: Long
)
