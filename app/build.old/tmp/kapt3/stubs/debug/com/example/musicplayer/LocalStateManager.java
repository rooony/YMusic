package com.example.musicplayer;

/**
 * 播放状态持久化管理器：把上次播放的歌曲、进度、播放队列和播放模式
 * 存入 SharedPreferences（`ymusic_state`），供下次启动时恢复。
 *
 * @property context 上下文
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0010\u0002\n\u0002\b\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010\n\u001a\u00020\tJ\u0006\u0010\u000b\u001a\u00020\fJ\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\t0\u000eJ\u000e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\tJ\u000e\u0010\u0012\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\tJ\u000e\u0010\u0014\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\fJ\u0014\u0010\u0016\u001a\u00020\u00102\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\t0\u000eR\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0018"}, d2 = {"Lcom/example/musicplayer/LocalStateManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "getLastPosition", "", "getLastSongId", "getPlayMode", "Lcom/example/musicplayer/PlayMode;", "getQueueSongIds", "", "saveLastPosition", "", "ms", "saveLastSongId", "songId", "savePlayMode", "mode", "saveQueue", "songIds", "app_debug"})
public final class LocalStateManager {
    
    /**
     * 播放状态所在的 SharedPreferences 文件。
     */
    private final android.content.SharedPreferences prefs = null;
    
    public LocalStateManager(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * 保存上次播放的歌曲 ID。
     */
    public final void saveLastSongId(long songId) {
    }
    
    /**
     * 读取上次播放的歌曲 ID；从未保存过返回 -1。
     */
    public final long getLastSongId() {
        return 0L;
    }
    
    /**
     * 保存上次播放的进度（毫秒）。
     */
    public final void saveLastPosition(long ms) {
    }
    
    /**
     * 读取上次播放的进度（毫秒）；默认 0。
     */
    public final long getLastPosition() {
        return 0L;
    }
    
    /**
     * 保存播放队列的歌曲 ID 列表（逗号分隔存储）。
     */
    public final void saveQueue(@org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.Long> songIds) {
    }
    
    /**
     * 读取播放队列的歌曲 ID 列表；解析失败的条目会被跳过。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<java.lang.Long> getQueueSongIds() {
        return null;
    }
    
    /**
     * 保存播放模式（按枚举名存储）。
     */
    public final void savePlayMode(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.PlayMode mode) {
    }
    
    /**
     * 读取播放模式；值非法时回退到列表循环。
     */
    @org.jetbrains.annotations.NotNull()
    public final com.example.musicplayer.PlayMode getPlayMode() {
        return null;
    }
}