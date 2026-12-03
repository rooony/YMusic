package com.example.musicplayer.data

/**
 * 从系统媒体库（MediaStore）扫描出的一首歌曲。
 *
 * 歌曲列表不持久化到数据库：每次启动都从磁盘重新扫描，
 * 仅在当前会话中保存在内存里。
 *
 * @property id MediaStore 中的音频 ID，同时作为收藏、播放记录等的关联键
 * @property title 歌曲标题
 * @property artist 歌手名
 * @property album 专辑名
 * @property duration 时长（毫秒）
 * @property uri 播放用的 content Uri 字符串
 * @property path 文件在磁盘上的绝对路径（可能为空）
 * @property albumArtUri 专辑封面的 content Uri（可能为空，为空时回退读取内嵌封面）
 */
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: String,
    val path: String = "",
    val albumArtUri: String? = null
)
