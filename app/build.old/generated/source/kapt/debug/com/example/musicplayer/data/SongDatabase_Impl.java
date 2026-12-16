package com.example.musicplayer.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SongDatabase_Impl extends SongDatabase {
  private volatile FavoriteSongDao _favoriteSongDao;

  private volatile RecentSongDao _recentSongDao;

  private volatile ExcludedFolderDao _excludedFolderDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(4) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `favorite_songs` (`songId` INTEGER NOT NULL, PRIMARY KEY(`songId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `recent_songs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `songId` INTEGER NOT NULL, `title` TEXT NOT NULL, `artist` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `excluded_folders` (`path` TEXT NOT NULL, PRIMARY KEY(`path`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '95003710a5736a8d5e0da70645d717e7')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `favorite_songs`");
        db.execSQL("DROP TABLE IF EXISTS `recent_songs`");
        db.execSQL("DROP TABLE IF EXISTS `excluded_folders`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsFavoriteSongs = new HashMap<String, TableInfo.Column>(1);
        _columnsFavoriteSongs.put("songId", new TableInfo.Column("songId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFavoriteSongs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFavoriteSongs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFavoriteSongs = new TableInfo("favorite_songs", _columnsFavoriteSongs, _foreignKeysFavoriteSongs, _indicesFavoriteSongs);
        final TableInfo _existingFavoriteSongs = TableInfo.read(db, "favorite_songs");
        if (!_infoFavoriteSongs.equals(_existingFavoriteSongs)) {
          return new RoomOpenHelper.ValidationResult(false, "favorite_songs(com.example.musicplayer.data.FavoriteSong).\n"
                  + " Expected:\n" + _infoFavoriteSongs + "\n"
                  + " Found:\n" + _existingFavoriteSongs);
        }
        final HashMap<String, TableInfo.Column> _columnsRecentSongs = new HashMap<String, TableInfo.Column>(5);
        _columnsRecentSongs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecentSongs.put("songId", new TableInfo.Column("songId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecentSongs.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecentSongs.put("artist", new TableInfo.Column("artist", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecentSongs.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRecentSongs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRecentSongs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRecentSongs = new TableInfo("recent_songs", _columnsRecentSongs, _foreignKeysRecentSongs, _indicesRecentSongs);
        final TableInfo _existingRecentSongs = TableInfo.read(db, "recent_songs");
        if (!_infoRecentSongs.equals(_existingRecentSongs)) {
          return new RoomOpenHelper.ValidationResult(false, "recent_songs(com.example.musicplayer.data.RecentSong).\n"
                  + " Expected:\n" + _infoRecentSongs + "\n"
                  + " Found:\n" + _existingRecentSongs);
        }
        final HashMap<String, TableInfo.Column> _columnsExcludedFolders = new HashMap<String, TableInfo.Column>(1);
        _columnsExcludedFolders.put("path", new TableInfo.Column("path", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExcludedFolders = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesExcludedFolders = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoExcludedFolders = new TableInfo("excluded_folders", _columnsExcludedFolders, _foreignKeysExcludedFolders, _indicesExcludedFolders);
        final TableInfo _existingExcludedFolders = TableInfo.read(db, "excluded_folders");
        if (!_infoExcludedFolders.equals(_existingExcludedFolders)) {
          return new RoomOpenHelper.ValidationResult(false, "excluded_folders(com.example.musicplayer.data.ExcludedFolder).\n"
                  + " Expected:\n" + _infoExcludedFolders + "\n"
                  + " Found:\n" + _existingExcludedFolders);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "95003710a5736a8d5e0da70645d717e7", "da40747ba0fa80fefa441a1cbff07822");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "favorite_songs","recent_songs","excluded_folders");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `favorite_songs`");
      _db.execSQL("DELETE FROM `recent_songs`");
      _db.execSQL("DELETE FROM `excluded_folders`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(FavoriteSongDao.class, FavoriteSongDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(RecentSongDao.class, RecentSongDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ExcludedFolderDao.class, ExcludedFolderDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public FavoriteSongDao favoriteSongDao() {
    if (_favoriteSongDao != null) {
      return _favoriteSongDao;
    } else {
      synchronized(this) {
        if(_favoriteSongDao == null) {
          _favoriteSongDao = new FavoriteSongDao_Impl(this);
        }
        return _favoriteSongDao;
      }
    }
  }

  @Override
  public RecentSongDao recentSongDao() {
    if (_recentSongDao != null) {
      return _recentSongDao;
    } else {
      synchronized(this) {
        if(_recentSongDao == null) {
          _recentSongDao = new RecentSongDao_Impl(this);
        }
        return _recentSongDao;
      }
    }
  }

  @Override
  public ExcludedFolderDao excludedFolderDao() {
    if (_excludedFolderDao != null) {
      return _excludedFolderDao;
    } else {
      synchronized(this) {
        if(_excludedFolderDao == null) {
          _excludedFolderDao = new ExcludedFolderDao_Impl(this);
        }
        return _excludedFolderDao;
      }
    }
  }
}
