package com.example.musicplayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 已排除（不参与扫描）的音乐目录。
 * 存放在 Room 表 `excluded_folders` 中，路径本身作为主键。
 *
 * @property path 目录的绝对路径（已归一化：反斜杠转正斜杠、去尾部斜杠）
 */
@Entity(tableName = "excluded_folders")
data class ExcludedFolder(
    @PrimaryKey val path: String
)
