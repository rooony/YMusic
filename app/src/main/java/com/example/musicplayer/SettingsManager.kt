package com.example.musicplayer

import android.content.Context

/**
 * 应用设置持久化管理器：音量、自动播放、界面显示项、
 * 主题色、深色模式、语言等均存入 SharedPreferences（`ymusic_settings`）。
 *
 * @property context 上下文
 */
class SettingsManager(context: Context) {
    /** 设置所在的 SharedPreferences 文件。 */
    private val prefs = context.getSharedPreferences("ymusic_settings", Context.MODE_PRIVATE)

    /** 保存播放音量（0f ~ 1f）。 */
    fun saveVolume(volume: Float) {
        prefs.edit().putFloat("volume", volume).apply()
    }

    /** 读取播放音量；默认满音量。 */
    fun getVolume(): Float = prefs.getFloat("volume", 1f)

    /** 保存是否自动播放（单曲播完后自动切下一首）。 */
    fun saveAutoPlay(value: Boolean) {
        prefs.edit().putBoolean("auto_play", value).apply()
    }

    /** 读取是否自动播放；默认开启。 */
    fun getAutoPlay(): Boolean = prefs.getBoolean("auto_play", true)

    /** 保存歌曲列表是否显示专辑封面。 */
    fun saveShowAlbumArt(value: Boolean) {
        prefs.edit().putBoolean("show_album_art", value).apply()
    }

    /** 读取歌曲列表是否显示专辑封面；默认关闭。 */
    fun getShowAlbumArt(): Boolean = prefs.getBoolean("show_album_art", false)

    /** 保存歌曲列表是否显示文件路径。 */
    fun saveShowPath(value: Boolean) {
        prefs.edit().putBoolean("show_path", value).apply()
    }

    /** 读取歌曲列表是否显示文件路径；默认显示。 */
    fun getShowPath(): Boolean = prefs.getBoolean("show_path", true)

    /** 保存正在播放动画的模式："gif"（GIF 动图）或 "frame"（帧动画）。 */
    fun savePlayingAnimationMode(value: String) {
        prefs.edit().putString("playing_animation_mode", value).apply()
    }

    /** 读取正在播放动画的模式；默认 "gif"。 */
    fun getPlayingAnimationMode(): String = prefs.getString("playing_animation_mode", "gif") ?: "gif"

    /** 保存是否显示正在播放动画。 */
    fun saveShowPlayingAnimation(value: Boolean) {
        prefs.edit().putBoolean("show_playing_animation", value).apply()
    }

    /** 读取是否显示正在播放动画；默认显示。 */
    fun getShowPlayingAnimation(): Boolean = prefs.getBoolean("show_playing_animation", true)

    /** 保存是否显示悬浮窗歌曲名称及播放控制按钮。 */
    fun saveShowFloatingPlayer(value: Boolean) {
        prefs.edit().putBoolean("show_floating_player", value).apply()
    }

    /** 读取是否显示悬浮窗歌曲名称及播放控制按钮；默认显示。 */
    fun getShowFloatingPlayer(): Boolean = prefs.getBoolean("show_floating_player", true)

    /** 保存主题色（ARGB 整型）。 */
    fun saveThemeColor(color: Int) {
        prefs.edit().putInt("theme_color", color).apply()
    }

    /** 读取主题色；默认红色（0xFFEF4444）。 */
    fun getThemeColor(): Int = prefs.getInt("theme_color", 0xFFEF4444.toInt())

    /** 保存是否深色模式。 */
    fun saveDarkMode(value: Boolean) {
        prefs.edit().putBoolean("dark_mode", value).apply()
    }

    /** 读取是否深色模式；默认深色。 */
    fun getDarkMode(): Boolean = prefs.getBoolean("dark_mode", true)

    /** 保存界面语言代码（见 [LanguageManager]）。 */
    fun saveLanguage(language: String) {
        prefs.edit().putString("language", language).apply()
    }

    /** 读取界面语言代码；默认中文。 */
    fun getLanguage(): String = prefs.getString("language", LanguageManager.LANG_ZH) ?: LanguageManager.LANG_ZH
}
