package com.example.musicplayer.ui;

/**
 * 待恢复到播放服务的状态快照：上次退出时的队列、当前歌曲和进度。
 * 由 [MusicViewModel] 在扫描完成后生成，Activity 拿到后推给
 * [com.example.musicplayer.service.MusicService.restoreQueuePaused]。
 *
 * @property queue 上次的播放队列
 * @property songId 上次播放的歌曲 ID
 * @property positionMs 上次的播放进度（毫秒）
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B#\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u00a2\u0006\u0002\u0010\bJ\u000f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u00c6\u0003J\t\u0010\u000f\u001a\u00020\u0006H\u00c6\u0003J\t\u0010\u0010\u001a\u00020\u0006H\u00c6\u0003J-\u0010\u0011\u001a\u00020\u00002\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u0006H\u00c6\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u0015\u001a\u00020\u0016H\u00d6\u0001J\t\u0010\u0017\u001a\u00020\u0018H\u00d6\u0001R\u0011\u0010\u0007\u001a\u00020\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\n\u00a8\u0006\u0019"}, d2 = {"Lcom/example/musicplayer/ui/PendingServiceRestore;", "", "queue", "", "Lcom/example/musicplayer/data/Song;", "songId", "", "positionMs", "(Ljava/util/List;JJ)V", "getPositionMs", "()J", "getQueue", "()Ljava/util/List;", "getSongId", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_debug"})
public final class PendingServiceRestore {
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.example.musicplayer.data.Song> queue = null;
    private final long songId = 0L;
    private final long positionMs = 0L;
    
    public PendingServiceRestore(@org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> queue, long songId, long positionMs) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.musicplayer.data.Song> getQueue() {
        return null;
    }
    
    public final long getSongId() {
        return 0L;
    }
    
    public final long getPositionMs() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.musicplayer.data.Song> component1() {
        return null;
    }
    
    public final long component2() {
        return 0L;
    }
    
    public final long component3() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.musicplayer.ui.PendingServiceRestore copy(@org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> queue, long songId, long positionMs) {
        return null;
    }
    
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
}