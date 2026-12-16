package com.example.musicplayer;

/**
 * 应用设置持久化管理器：音量、自动播放、界面显示项、
 * 主题色、深色模式、语言等均存入 SharedPreferences（`ymusic_settings`）。
 *
 * @property context 上下文
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0002\n\u0002\b\r\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010\n\u001a\u00020\tJ\u0006\u0010\u000b\u001a\u00020\fJ\u0006\u0010\r\u001a\u00020\fJ\u0006\u0010\u000e\u001a\u00020\tJ\u0006\u0010\u000f\u001a\u00020\tJ\u0006\u0010\u0010\u001a\u00020\tJ\u0006\u0010\u0011\u001a\u00020\u0012J\u0006\u0010\u0013\u001a\u00020\u0014J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\tJ\u000e\u0010\u0018\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\tJ\u000e\u0010\u0019\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\fJ\u000e\u0010\u001b\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\fJ\u000e\u0010\u001c\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\tJ\u000e\u0010\u001d\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\tJ\u000e\u0010\u001e\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\tJ\u000e\u0010\u001f\u001a\u00020\u00162\u0006\u0010 \u001a\u00020\u0012J\u000e\u0010!\u001a\u00020\u00162\u0006\u0010\"\u001a\u00020\u0014R\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006#"}, d2 = {"Lcom/example/musicplayer/SettingsManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "getAutoPlay", "", "getDarkMode", "getLanguage", "", "getPlayingAnimationMode", "getShowAlbumArt", "getShowPath", "getShowPlayingAnimation", "getThemeColor", "", "getVolume", "", "saveAutoPlay", "", "value", "saveDarkMode", "saveLanguage", "language", "savePlayingAnimationMode", "saveShowAlbumArt", "saveShowPath", "saveShowPlayingAnimation", "saveThemeColor", "color", "saveVolume", "volume", "app_debug"})
public final class SettingsManager {
    
    /**
     * 设置所在的 SharedPreferences 文件。
     */
    private final android.content.SharedPreferences prefs = null;
    
    public SettingsManager(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * 保存播放音量（0f ~ 1f）。
     */
    public final void saveVolume(float volume) {
    }
    
    /**
     * 读取播放音量；默认满音量。
     */
    public final float getVolume() {
        return 0.0F;
    }
    
    /**
     * 保存是否自动播放（单曲播完后自动切下一首）。
     */
    public final void saveAutoPlay(boolean value) {
    }
    
    /**
     * 读取是否自动播放；默认开启。
     */
    public final boolean getAutoPlay() {
        return false;
    }
    
    /**
     * 保存歌曲列表是否显示专辑封面。
     */
    public final void saveShowAlbumArt(boolean value) {
    }
    
    /**
     * 读取歌曲列表是否显示专辑封面；默认关闭。
     */
    public final boolean getShowAlbumArt() {
        return false;
    }
    
    /**
     * 保存歌曲列表是否显示文件路径。
     */
    public final void saveShowPath(boolean value) {
    }
    
    /**
     * 读取歌曲列表是否显示文件路径；默认显示。
     */
    public final boolean getShowPath() {
        return false;
    }
    
    /**
     * 保存正在播放动画的模式："gif"（GIF 动图）或 "frame"（帧动画）。
     */
    public final void savePlayingAnimationMode(@org.jetbrains.annotations.NotNull()
    java.lang.String value) {
    }
    
    /**
     * 读取正在播放动画的模式；默认 "gif"。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPlayingAnimationMode() {
        return null;
    }
    
    /**
     * 保存是否显示正在播放动画。
     */
    public final void saveShowPlayingAnimation(boolean value) {
    }
    
    /**
     * 读取是否显示正在播放动画；默认显示。
     */
    public final boolean getShowPlayingAnimation() {
        return false;
    }
    
    /**
     * 保存主题色（ARGB 整型）。
     */
    public final void saveThemeColor(int color) {
    }
    
    /**
     * 读取主题色；默认红色（0xFFEF4444）。
     */
    public final int getThemeColor() {
        return 0;
    }
    
    /**
     * 保存是否深色模式。
     */
    public final void saveDarkMode(boolean value) {
    }
    
    /**
     * 读取是否深色模式；默认深色。
     */
    public final boolean getDarkMode() {
        return false;
    }
    
    /**
     * 保存界面语言代码（见 [LanguageManager]）。
     */
    public final void saveLanguage(@org.jetbrains.annotations.NotNull()
    java.lang.String language) {
    }
    
    /**
     * 读取界面语言代码；默认中文。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getLanguage() {
        return null;
    }
}