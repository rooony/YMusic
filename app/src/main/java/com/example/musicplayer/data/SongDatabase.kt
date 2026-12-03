package com.example.musicplayer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 应用的主数据库（Room）。
 *
 * 持久化收藏、最近播放和排除目录；歌曲本身不再入库，
 * 每次启动从媒体库重新扫描。
 */
@Database(
    entities = [
        FavoriteSong::class,
        RecentSong::class,
        ExcludedFolder::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SongDatabase : RoomDatabase() {
    /** 收藏表 DAO。 */
    abstract fun favoriteSongDao(): FavoriteSongDao

    /** 最近播放表 DAO。 */
    abstract fun recentSongDao(): RecentSongDao

    /** 排除目录表 DAO。 */
    abstract fun excludedFolderDao(): ExcludedFolderDao

    companion object {
        /** 版本 3 -> 4 迁移：歌曲不再持久化，改为每次启动重新扫描。删除 songs 表，保留收藏、最近播放和排除目录。 */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS songs")
            }
        }

        /** 单例实例，双重检查锁保证线程安全。 */
        @Volatile
        private var INSTANCE: SongDatabase? = null

        /** 获取数据库单例（使用 applicationContext，避免内存泄漏）。 */
        fun getInstance(context: Context): SongDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SongDatabase::class.java,
                    "music_database"
                )
                    .addMigrations(MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
