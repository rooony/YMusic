package com.example.musicplayer.data;

/**
 * 应用的主数据库（Room）。
 *
 * 持久化收藏、最近播放和排除目录；歌曲本身不再入库，
 * 每次启动从媒体库重新扫描。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\'\u0018\u0000 \t2\u00020\u0001:\u0001\tB\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&J\b\u0010\u0007\u001a\u00020\bH&\u00a8\u0006\n"}, d2 = {"Lcom/example/musicplayer/data/SongDatabase;", "Landroidx/room/RoomDatabase;", "()V", "excludedFolderDao", "Lcom/example/musicplayer/data/ExcludedFolderDao;", "favoriteSongDao", "Lcom/example/musicplayer/data/FavoriteSongDao;", "recentSongDao", "Lcom/example/musicplayer/data/RecentSongDao;", "Companion", "app_debug"})
@androidx.room.Database(entities = {com.example.musicplayer.data.FavoriteSong.class, com.example.musicplayer.data.RecentSong.class, com.example.musicplayer.data.ExcludedFolder.class}, version = 4, exportSchema = false)
public abstract class SongDatabase extends androidx.room.RoomDatabase {
    
    /**
     * 版本 3 -> 4 迁移：歌曲不再持久化，改为每次启动重新扫描。删除 songs 表，保留收藏、最近播放和排除目录。
     */
    @org.jetbrains.annotations.NotNull()
    private static final androidx.room.migration.Migration MIGRATION_3_4 = null;
    
    /**
     * 单例实例，双重检查锁保证线程安全。
     */
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.example.musicplayer.data.SongDatabase INSTANCE;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.musicplayer.data.SongDatabase.Companion Companion = null;
    
    public SongDatabase() {
        super();
    }
    
    /**
     * 收藏表 DAO。
     */
    @org.jetbrains.annotations.NotNull()
    public abstract com.example.musicplayer.data.FavoriteSongDao favoriteSongDao();
    
    /**
     * 最近播放表 DAO。
     */
    @org.jetbrains.annotations.NotNull()
    public abstract com.example.musicplayer.data.RecentSongDao recentSongDao();
    
    /**
     * 排除目录表 DAO。
     */
    @org.jetbrains.annotations.NotNull()
    public abstract com.example.musicplayer.data.ExcludedFolderDao excludedFolderDao();
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tR\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\n"}, d2 = {"Lcom/example/musicplayer/data/SongDatabase$Companion;", "", "()V", "INSTANCE", "Lcom/example/musicplayer/data/SongDatabase;", "MIGRATION_3_4", "Landroidx/room/migration/Migration;", "getInstance", "context", "Landroid/content/Context;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * 获取数据库单例（使用 applicationContext，避免内存泄漏）。
         */
        @org.jetbrains.annotations.NotNull()
        public final com.example.musicplayer.data.SongDatabase getInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}