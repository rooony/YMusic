package com.example.musicplayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * 已排除目录表的 Room 数据访问接口。
 */
@Dao
interface ExcludedFolderDao {
    /** 新增一个排除目录；若已存在则替换。 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFolder(folder: ExcludedFolder)

    /** 移除指定路径的排除目录（重新纳入扫描）。 */
    @Query("DELETE FROM excluded_folders WHERE path = :path")
    suspend fun removeFolder(path: String)

    /** 返回所有排除目录，按路径升序排列。 */
    @Query("SELECT * FROM excluded_folders ORDER BY path ASC")
    suspend fun getFolders(): List<ExcludedFolder>
}
