package com.example.musicplayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 最近播放记录。存放在 Room 表 `recent_songs` 中，
 * 保存歌曲 ID、标题和歌手的快照（歌曲本身不持久化，这里冗余存一份用于展示）。
 *
 * @property id 自增主键
 * @property songId 歌曲的 MediaStore ID
 * @property title 播放时的歌曲标题快照
 * @property artist 播放时的歌手快照
 * @property timestamp 记录时间（毫秒），用于按时间倒序排列
 */
@Entity(tableName = "recent_songs")
data class RecentSong(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val title: String,
    val artist: String,
    val timestamp: Long = System.currentTimeMillis()
)
