package com.example.musicplayer

/**
 * 播放模式，决定切歌时下一首/上一首的选取方式。
 */
enum class PlayMode {
    /** 列表循环：顺序播放，到末尾后回到第一首 */
    LIST_LOOP,
    /** 随机播放：随机选取下一首（避免与当前歌曲相同） */
    SHUFFLE,
    /** 单曲循环：始终重播当前歌曲 */
    SINGLE_LOOP
}
