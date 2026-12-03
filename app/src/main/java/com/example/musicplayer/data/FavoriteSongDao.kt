package com.example.musicplayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * 收藏表的 Room 数据访问接口。
 */
@Dao
interface FavoriteSongDao {
    /** 收藏一首歌；若已收藏则忽略（不做任何修改）。 */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(song: FavoriteSong)

    /** 取消收藏指定 ID 的歌曲。 */
    @Query("DELETE FROM favorite_songs WHERE songId = :songId")
    suspend fun removeFavorite(songId: Long)

    /** 清空所有收藏。 */
    @Query("DELETE FROM favorite_songs")
    suspend fun clearFavorites()

    /** 返回所有已收藏的歌曲 ID 列表。 */
    @Query("SELECT songId FROM favorite_songs")
    suspend fun getFavoriteIds(): List<Long>

    /** 判断指定歌曲是否已收藏。 */
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_songs WHERE songId = :songId)")
    suspend fun isFavorite(songId: Long): Boolean
}
