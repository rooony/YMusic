package com.example.musicplayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/**
 * 最近播放表的 Room 数据访问接口。
 */
@Dao
interface RecentSongDao {
    /** 插入一条最近播放记录。 */
    @Insert
    suspend fun insertRecent(song: RecentSong)

    /** 返回最近播放记录，按时间倒序，最多 20 条。 */
    @Query("SELECT * FROM recent_songs ORDER BY timestamp DESC LIMIT 20")
    suspend fun getRecentSongs(): List<RecentSong>
}
