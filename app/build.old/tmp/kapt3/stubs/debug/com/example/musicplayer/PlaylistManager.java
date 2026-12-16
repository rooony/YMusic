package com.example.musicplayer;

/**
 * 歌单持久化管理器：把歌单列表以 JSON 形式
 * 存入 SharedPreferences（`ymusic_playlists`）。
 *
 * @property context 上下文
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tJ\u0014\u0010\u000b\u001a\u00020\f2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\n0\tR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/example/musicplayer/PlaylistManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "loadPlaylists", "", "Lcom/example/musicplayer/Playlist;", "savePlaylists", "", "playlists", "app_debug"})
public final class PlaylistManager {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    
    /**
     * 歌单所在的 SharedPreferences 文件。
     */
    private final android.content.SharedPreferences prefs = null;
    
    public PlaylistManager(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * 序列化并保存歌单列表，覆盖旧数据。
     */
    public final void savePlaylists(@org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.Playlist> playlists) {
    }
    
    /**
     * 读取已保存的歌单列表；从未保存过则返回空列表。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.musicplayer.Playlist> loadPlaylists() {
        return null;
    }
}