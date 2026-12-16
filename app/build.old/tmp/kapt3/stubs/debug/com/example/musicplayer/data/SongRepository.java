package com.example.musicplayer.data;

/**
 * 数据仓库：封装歌曲扫描（MediaStore）与收藏 / 最近播放 / 排除目录
 * 的 Room 读写，是 ViewModel 访问数据的唯一入口。
 *
 * @property context 上下文
 * @property database Room 数据库实例
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u000b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0086@\u00a2\u0006\u0002\u0010\u0011J\u0016\u0010\u0012\u001a\u00020\u000e2\u0006\u0010\u0013\u001a\u00020\u0014H\u0086@\u00a2\u0006\u0002\u0010\u0015J\u000e\u0010\u0016\u001a\u00020\u000eH\u0086@\u00a2\u0006\u0002\u0010\u0017J\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00100\u0019H\u0086@\u00a2\u0006\u0002\u0010\u0017J\u0014\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00100\u0019H\u0086@\u00a2\u0006\u0002\u0010\u0017J\u0014\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001c0\u0019H\u0086@\u00a2\u0006\u0002\u0010\u0017J\u0014\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\u0019H\u0086@\u00a2\u0006\u0002\u0010\u0017J\u0016\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\u001cH\u0086@\u00a2\u0006\u0002\u0010\"J\u001e\u0010#\u001a\u00020 2\u0006\u0010$\u001a\u00020\u00102\f\u0010%\u001a\b\u0012\u0004\u0012\u00020\u00100\u0019H\u0002J\u0010\u0010&\u001a\u00020\u00102\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u001c\u0010\'\u001a\b\u0012\u0004\u0012\u00020\u00140\u00192\f\u0010%\u001a\b\u0012\u0004\u0012\u00020\u00100\u0019H\u0002J\u0016\u0010(\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0086@\u00a2\u0006\u0002\u0010\u0011J\u0014\u0010)\u001a\b\u0012\u0004\u0012\u00020\u00140\u0019H\u0086@\u00a2\u0006\u0002\u0010\u0017J\u0016\u0010*\u001a\u00020\u000e2\u0006\u0010!\u001a\u00020\u001cH\u0086@\u00a2\u0006\u0002\u0010\"R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006+"}, d2 = {"Lcom/example/musicplayer/data/SongRepository;", "", "context", "Landroid/content/Context;", "database", "Lcom/example/musicplayer/data/SongDatabase;", "(Landroid/content/Context;Lcom/example/musicplayer/data/SongDatabase;)V", "excludedFolderDao", "Lcom/example/musicplayer/data/ExcludedFolderDao;", "favoriteDao", "Lcom/example/musicplayer/data/FavoriteSongDao;", "recentDao", "Lcom/example/musicplayer/data/RecentSongDao;", "addExcludedFolder", "", "path", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "addRecentPlay", "song", "Lcom/example/musicplayer/data/Song;", "(Lcom/example/musicplayer/data/Song;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "clearFavorites", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getDefaultExcludedFolders", "", "getExcludedFolders", "getFavoriteSongIds", "", "getRecentSongs", "Lcom/example/musicplayer/data/RecentSong;", "isFavorite", "", "songId", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "isInExcludedFolder", "songPath", "excludedFolders", "normalizePath", "readLocalSongs", "removeExcludedFolder", "scanSongs", "toggleFavorite", "app_debug"})
public final class SongRepository {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.data.SongDatabase database = null;
    
    /**
     * 收藏表 DAO。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.data.FavoriteSongDao favoriteDao = null;
    
    /**
     * 最近播放表 DAO。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.data.RecentSongDao recentDao = null;
    
    /**
     * 排除目录表 DAO。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.data.ExcludedFolderDao excludedFolderDao = null;
    
    public SongRepository(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.SongDatabase database) {
        super();
    }
    
    /**
     * 扫描系统媒体库并返回全部歌曲（已排除排除目录下的歌曲）。
     * 结果不做持久化，仅由调用方在当前会话中保存在内存里。
     *
     * 附带的清理逻辑：
     * 1. 数据库中已不再包含任何音乐的排除目录会被移除；
     * 2. 默认排除目录（Android、Download）只在确实包含音乐时才排除。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object scanSongs(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.example.musicplayer.data.Song>> $completion) {
        return null;
    }
    
    /**
     * 新增一个排除目录（归一化路径后入库）。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object addExcludedFolder(@org.jetbrains.annotations.NotNull()
    java.lang.String path, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * 移除一个排除目录（重新纳入扫描）。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object removeExcludedFolder(@org.jetbrains.annotations.NotNull()
    java.lang.String path, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * 返回当前所有排除目录的路径列表。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getExcludedFolders(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<java.lang.String>> $completion) {
        return null;
    }
    
    /**
     * 返回默认排除目录（系统公共存储下噪声较多的目录）。
     * 目前为 Android（应用私有数据）与 Download（下载目录）。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getDefaultExcludedFolders(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<java.lang.String>> $completion) {
        return null;
    }
    
    /**
     * 收藏 / 取消收藏指定歌曲（按当前状态取反）。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object toggleFavorite(long songId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * 判断指定歌曲是否已收藏。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object isFavorite(long songId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    /**
     * 返回所有已收藏歌曲的 ID 列表。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getFavoriteSongIds(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<java.lang.Long>> $completion) {
        return null;
    }
    
    /**
     * 清空所有收藏。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object clearFavorites(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * 记录一次最近播放（写入歌曲 ID 与标题、歌手快照）。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object addRecentPlay(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.Song song, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * 返回最近播放记录（最多 20 条，按时间倒序）。
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getRecentSongs(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.example.musicplayer.data.RecentSong>> $completion) {
        return null;
    }
    
    /**
     * 从 MediaStore 读取全部音频（IS_MUSIC 标记），过滤掉
     * [excludedFolders] 中的目录，并按「标题 → 歌手 → ID」排序，
     * 与旧版数据库的排序保持一致。
     */
    private final java.util.List<com.example.musicplayer.data.Song> readLocalSongs(java.util.List<java.lang.String> excludedFolders) {
        return null;
    }
    
    /**
     * 判断歌曲路径是否位于任一排除目录（前缀匹配，忽略大小写）。
     */
    private final boolean isInExcludedFolder(java.lang.String songPath, java.util.List<java.lang.String> excludedFolders) {
        return false;
    }
    
    /**
     * 路径归一化：反斜杠转正斜杠、去首尾空白、去尾部斜杠。
     */
    private final java.lang.String normalizePath(java.lang.String path) {
        return null;
    }
}