package com.example.musicplayer.ui

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicplayer.AlbumArtManager
import com.example.musicplayer.AlbumInfo
import com.example.musicplayer.ArtistInfo
import com.example.musicplayer.LanguageManager
import com.example.musicplayer.LocalStateManager
import com.example.musicplayer.PlayMode
import com.example.musicplayer.Playlist
import com.example.musicplayer.PlaylistManager
import com.example.musicplayer.SettingsManager
import com.example.musicplayer.data.RecentSong
import com.example.musicplayer.data.Song
import com.example.musicplayer.data.SongDatabase
import com.example.musicplayer.data.SongRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

/** 启动加载动画的最短展示时长（毫秒），避免一闪而过的加载页。 */
private const val MIN_LOADING_MS = 400L

/**
 * 待恢复到播放服务的状态快照：上次退出时的队列、当前歌曲和进度。
 * 由 [MusicViewModel] 在扫描完成后生成，Activity 拿到后推给
 * [com.example.musicplayer.service.MusicService.restoreQueuePaused]。
 *
 * @property queue 上次的播放队列
 * @property songId 上次播放的歌曲 ID
 * @property positionMs 上次的播放进度（毫秒）
 */
data class PendingServiceRestore(
    val queue: List<Song>,
    val songId: Long,
    val positionMs: Long
)

/**
 * 主界面 ViewModel：持有全部 UI 状态（StateFlow），封装歌曲扫描、
 * 收藏 / 最近播放 / 歌单 / 排除目录的读写，以及各设置的持久化。
 */
class MusicViewModel(application: Application) : AndroidViewModel(application) {

    /** 通用 SharedPreferences（`ymusic_pref`）。 */
    private val prefs = application.getSharedPreferences("ymusic_pref", Context.MODE_PRIVATE)
    /** 播放状态持久化管理器。 */
    private val localStateManager = LocalStateManager(application.applicationContext)
    /** 歌单管理器。 */
    private val playlistManager = PlaylistManager(application.applicationContext)
    /** 专辑封面管理器。 */
    private val albumArtManager = AlbumArtManager(application.applicationContext)
    /** 应用设置管理器。 */
    private val settingsManager = SettingsManager(application.applicationContext)

    /** 数据仓库：媒体库扫描 + Room 读写。 */
    private val repository: SongRepository =
        SongRepository(application.applicationContext, SongDatabase.getInstance(application))

    /** 全部歌曲（本次扫描结果，内存态）。 */
    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    /** 全部歌曲（对外只读）。 */
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    /** 按 [searchText] 过滤后的歌曲列表。 */
    private val _filteredSongs = MutableStateFlow<List<Song>>(emptyList())
    /** 按 [searchText] 过滤后的歌曲列表（对外只读）。 */
    val filteredSongs: StateFlow<List<Song>> = _filteredSongs.asStateFlow()

    /** 收藏的歌曲列表（由全量列表与收藏 ID 派生）。 */
    private val _favoriteSongs = MutableStateFlow<List<Song>>(emptyList())
    /** 收藏的歌曲列表（对外只读）。 */
    val favoriteSongs: StateFlow<List<Song>> = _favoriteSongs.asStateFlow()

    /** 当前播放的歌曲；未播放为 null。 */
    private val _currentSong = MutableStateFlow<Song?>(null)
    /** 当前播放的歌曲（对外只读）。 */
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    /** 是否正在播放。 */
    private val _isPlaying = MutableStateFlow(false)
    /** 是否正在播放（对外只读）。 */
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    /** 已收藏歌曲的 ID 集合。 */
    private val _favoriteIds = MutableStateFlow<Set<Long>>(emptySet())
    /** 已收藏歌曲的 ID 集合（对外只读）。 */
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds.asStateFlow()

    /** 最近播放的歌曲列表（由数据库记录映射回歌曲）。 */
    private val _recentSongs = MutableStateFlow<List<Song>>(emptyList())
    /** 最近播放的歌曲列表（对外只读）。 */
    val recentSongs: StateFlow<List<Song>> = _recentSongs.asStateFlow()

    /** 数据库中的最近播放原始记录（含可能已不存在的歌曲）。 */
    private val _recentRaw = MutableStateFlow<List<RecentSong>>(emptyList())

    /** 搜索框文本。 */
    private val _searchText = MutableStateFlow("")
    /** 搜索框文本（对外只读）。 */
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    /** 已排除目录列表。 */
    private val _excludedFolders = MutableStateFlow<List<String>>(emptyList())
    /** 已排除目录列表（对外只读）。 */
    val excludedFolders: StateFlow<List<String>> = _excludedFolders.asStateFlow()

    /** 包含音乐的目录列表（从歌曲路径聚合而来）。 */
    private val _musicFolders = MutableStateFlow<List<String>>(emptyList())
    /** 包含音乐的目录列表（对外只读）。 */
    val musicFolders: StateFlow<List<String>> = _musicFolders.asStateFlow()

    /** 待恢复到播放服务的状态；扫描完成后设置一次。 */
    private val _pendingServiceRestore = MutableStateFlow<PendingServiceRestore?>(null)
    /** 待恢复到播放服务的状态（对外只读）。 */
    val pendingServiceRestore: StateFlow<PendingServiceRestore?> = _pendingServiceRestore.asStateFlow()

    /** 是否深色模式。 */
    private val _isDark = MutableStateFlow(settingsManager.getDarkMode())
    /** 是否深色模式（对外只读）。 */
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    /** 专辑聚合列表。 */
    private val _albums = MutableStateFlow<List<AlbumInfo>>(emptyList())
    /** 专辑聚合列表（对外只读）。 */
    val albums: StateFlow<List<AlbumInfo>> = _albums.asStateFlow()

    /** 歌手聚合列表。 */
    private val _artists = MutableStateFlow<List<ArtistInfo>>(emptyList())
    /** 歌手聚合列表（对外只读）。 */
    val artists: StateFlow<List<ArtistInfo>> = _artists.asStateFlow()

    /** 当前播放队列（UI 侧副本，与服务同步）。 */
    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    /** 当前播放队列（对外只读）。 */
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    /** 当前播放进度（毫秒），由轮询更新。 */
    private val _currentPositionMs = MutableStateFlow(0L)
    /** 当前播放进度（毫秒）（对外只读）。 */
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    /** 当前歌曲总时长（毫秒）。 */
    private val _durationMs = MutableStateFlow(0L)
    /** 当前歌曲总时长（毫秒）（对外只读）。 */
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    /** 播放模式。 */
    private val _playMode = MutableStateFlow(localStateManager.getPlayMode())
    /** 播放模式（对外只读）。 */
    val playMode: StateFlow<PlayMode> = _playMode.asStateFlow()

    /** 歌单列表。 */
    private val _playlists = MutableStateFlow(playlistManager.loadPlaylists())
    /** 歌单列表（对外只读）。 */
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    /** 播放音量（0f ~ 1f）。 */
    private val _volume = MutableStateFlow(settingsManager.getVolume())
    /** 播放音量（对外只读）。 */
    val volume: StateFlow<Float> = _volume.asStateFlow()

    /** 是否自动播放（播完自动切下一首）。 */
    private val _autoPlay = MutableStateFlow(settingsManager.getAutoPlay())
    /** 是否自动播放（对外只读）。 */
    val autoPlay: StateFlow<Boolean> = _autoPlay.asStateFlow()

    /** 列表是否显示专辑封面。 */
    private val _showAlbumArt = MutableStateFlow(settingsManager.getShowAlbumArt())
    /** 列表是否显示专辑封面（对外只读）。 */
    val showAlbumArt: StateFlow<Boolean> = _showAlbumArt.asStateFlow()

    /** 列表是否显示歌曲路径。 */
    private val _showPath = MutableStateFlow(settingsManager.getShowPath())
    /** 列表是否显示歌曲路径（对外只读）。 */
    val showPath: StateFlow<Boolean> = _showPath.asStateFlow()

    /** 正在播放动画模式："gif" 或 "frame"。 */
    private val _playingAnimationMode = MutableStateFlow(settingsManager.getPlayingAnimationMode())
    /** 正在播放动画模式（对外只读）。 */
    val playingAnimationMode: StateFlow<String> = _playingAnimationMode.asStateFlow()

    /** 是否显示正在播放动画。 */
    private val _showPlayingAnimation = MutableStateFlow(settingsManager.getShowPlayingAnimation())
    /** 是否显示正在播放动画（对外只读）。 */
    val showPlayingAnimation: StateFlow<Boolean> = _showPlayingAnimation.asStateFlow()

    /** 是否显示悬浮窗歌曲名称及播放控制按钮。 */
    private val _showFloatingPlayer = MutableStateFlow(settingsManager.getShowFloatingPlayer())
    /** 是否显示悬浮窗歌曲名称及播放控制按钮（对外只读）。 */
    val showFloatingPlayer: StateFlow<Boolean> = _showFloatingPlayer.asStateFlow()

    /** 主题色（ARGB）。 */
    private val _themeColor = MutableStateFlow(settingsManager.getThemeColor())
    /** 主题色（对外只读）。 */
    val themeColor: StateFlow<Int> = _themeColor.asStateFlow()

    /** 界面语言代码。 */
    private val _language = MutableStateFlow(settingsManager.getLanguage())
    /** 界面语言代码（对外只读）。 */
    val language: StateFlow<String> = _language.asStateFlow()

    /** 启动加载是否尚未完成（加载遮罩可见）。 */
    private val _isLoading = MutableStateFlow(true)
    /** 启动加载是否尚未完成（对外只读）。 */
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** 是否正在扫描媒体库。 */
    private val _isScanning = MutableStateFlow(false)
    /** 是否正在扫描媒体库（对外只读）。 */
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    /** 初始化：建立派生列表的响应式管道（搜索过滤、收藏、最近播放）。 */
    init {
        viewModelScope.launch {
            combine(_songs, _searchText) { songs, query ->
                if (query.isBlank()) {
                    songs
                } else {
                    songs.filter {
                        it.title.contains(query, ignoreCase = true) ||
                                it.artist.contains(query, ignoreCase = true) ||
                                it.album.contains(query, ignoreCase = true)
                    }
                }
            }
                .flowOn(Dispatchers.Default)
                .collect { _filteredSongs.value = it }
        }

        viewModelScope.launch {
            combine(_songs, _favoriteIds) { songs, favIds ->
                if (favIds.isEmpty()) {
                    emptyList()
                } else {
                    songs.filter { favIds.contains(it.id) }
                }
            }
                .flowOn(Dispatchers.Default)
                .collect { _favoriteSongs.value = it }
        }

        viewModelScope.launch {
            combine(_songs, _recentRaw) { songs, recents ->
                if (recents.isEmpty()) {
                    emptyList()
                } else {
                    val map = songs.associateBy { it.id }
                    recents.mapNotNull { map[it.songId] }
                }
            }
                .flowOn(Dispatchers.Default)
                .collect { _recentSongs.value = it }
        }

        viewModelScope.launch {
            refreshExcludedFolders()
        }
    }

    /** 切换界面语言并持久化（Activity 随后重建生效）。 */
    fun setLanguage(languageCode: String) {
        _language.value = languageCode
        settingsManager.saveLanguage(languageCode)
    }

    /** 更新搜索文本，触发 [filteredSongs] 重算。 */
    fun setSearchText(text: String) {
        _searchText.value = text
    }

    /** 切换深色 / 浅色模式并持久化。 */
    fun toggleTheme() {
        val newValue = !_isDark.value
        _isDark.value = newValue
        settingsManager.saveDarkMode(newValue)
    }

    /** 设置主题色并持久化。 */
    fun setThemeColor(color: Int) {
        _themeColor.value = color
        settingsManager.saveThemeColor(color)
    }

    /** 设置播放音量并持久化（服务侧由 Activity 同步）。 */
    fun setVolume(value: Float) {
        _volume.value = value
        settingsManager.saveVolume(value)
    }

    /** 设置是否自动播放并持久化。 */
    fun setAutoPlay(value: Boolean) {
        _autoPlay.value = value
        settingsManager.saveAutoPlay(value)
    }

    /** 设置列表是否显示专辑封面并持久化。 */
    fun setShowAlbumArt(value: Boolean) {
        _showAlbumArt.value = value
        settingsManager.saveShowAlbumArt(value)
    }

    /** 设置列表是否显示歌曲路径并持久化。 */
    fun setShowPath(value: Boolean) {
        _showPath.value = value
        settingsManager.saveShowPath(value)
    }

    /** 设置正在播放动画模式（"gif" / "frame"）并持久化。 */
    fun setPlayingAnimationMode(value: String) {
        _playingAnimationMode.value = value
        settingsManager.savePlayingAnimationMode(value)
    }

    /** 设置是否显示正在播放动画并持久化。 */
    fun setShowPlayingAnimation(value: Boolean) {
        _showPlayingAnimation.value = value
        settingsManager.saveShowPlayingAnimation(value)
    }

    /** 设置是否显示悬浮窗歌曲名称及播放控制按钮并持久化。 */
    fun setShowFloatingPlayer(value: Boolean) {
        _showFloatingPlayer.value = value
        settingsManager.saveShowFloatingPlayer(value)
    }

    /** 设置播放模式并持久化。 */
    fun setPlayMode(mode: PlayMode) {
        _playMode.value = mode
        localStateManager.savePlayMode(mode)
    }

    /**
     * 保存当前歌曲与进度（如退出时调用）。
     *
     * @param song 当前歌曲；为 null 时只保存进度
     */
    fun saveSongState(song: Song?, positionMs: Long) {
        if (song != null) localStateManager.saveLastSongId(song.id)
        localStateManager.saveLastPosition(positionMs)
    }

    /**
     * 返回持久化中保存的上次播放状态：[Pair.first] 为歌曲 ID
     * （无记录时 -1），[Pair.second] 为进度（毫秒）。
     */
    fun restorePlaybackState(): Pair<Long, Long> {
        val songId = localStateManager.getLastSongId()
        val position = localStateManager.getLastPosition()
        return Pair(songId, position)
    }

    /**
     * 扫描完成后调用：把持久化的队列、当前歌曲和进度打包成
     * [PendingServiceRestore]，等 Activity 推给播放服务恢复（不自动播放）。
     */
    private fun restoreSavedPlayback() {
        val ids = localStateManager.getQueueSongIds()
        if (ids.isEmpty()) return
        val map = _songs.value.associateBy { it.id }
        val restored = ids.mapNotNull { map[it] }
        if (restored.isEmpty()) return
        _queue.value = restored
        val lastId = localStateManager.getLastSongId()
        val current = restored.firstOrNull { it.id == lastId } ?: restored.first()
        _currentSong.value = current
        _pendingServiceRestore.value = PendingServiceRestore(
            queue = restored,
            songId = current.id,
            positionMs = localStateManager.getLastPosition()
        )
    }

    /** 新建一个歌单并持久化。 */
    fun createPlaylist(name: String, songs: List<Song>) {
        val newList = _playlists.value.toMutableList()
        newList.add(Playlist(name, songs.map { it.id }))
        _playlists.value = newList
        playlistManager.savePlaylists(newList)
    }

    /** 向指定名称的歌单追加一首歌（歌单不存在则忽略）。 */
    fun addSongToPlaylist(playlistName: String, song: Song) {
        val newList = _playlists.value.toMutableList()
        val foundIndex = newList.indexOfFirst { it.name == playlistName }
        if (foundIndex >= 0) {
            val updated = newList[foundIndex].copy(
                songs = newList[foundIndex].songs + song.id
            )
            newList[foundIndex] = updated
            _playlists.value = newList
            playlistManager.savePlaylists(newList)
        }
    }

    /** 删除指定名称的歌单并持久化。 */
    fun deletePlaylist(name: String) {
        val newList = _playlists.value.filterNot { it.name == name }
        _playlists.value = newList
        playlistManager.savePlaylists(newList)
    }

    /** 返回指定名称歌单的歌曲列表（映射回当前扫描到的歌曲）。 */
    fun getPlaylistByName(name: String): List<Song> {
        val found = _playlists.value.find { it.name == name } ?: return emptyList()
        val map = _songs.value.associateBy { it.id }
        return found.songs.mapNotNull { map[it] }
    }

    /**
     * 返回按当前搜索文本过滤后的歌曲列表（一次性快照，
     * 供点击播放时确定所在列表使用）。
     */
    fun getFilteredSongs(): List<Song> {
        val q = _searchText.value.trim()
        return if (q.isEmpty()) {
            _songs.value
        } else {
            _songs.value.filter {
                it.title.contains(q, ignoreCase = true) ||
                it.artist.contains(q, ignoreCase = true) ||
                it.album.contains(q, ignoreCase = true)
            }
        }
    }

    /**
     * 应用启动时调用（存储权限已授予后）：扫描全盘歌曲并恢复上次的播放状态。
     * 歌曲不再持久化：每次启动都从磁盘重新扫描，保存在内存中供本会话使用。
     */
    fun initialize() {
        viewModelScope.launch {
            performScan()
            restoreSavedPlayback()
        }
    }

    /** 用户手动触发的扫描：重新扫描磁盘并替换内存中的歌曲列表。 */
    fun refreshSongs() {
        viewModelScope.launch { performScan() }
    }

    /** 提前结束启动加载遮罩（如存储权限被拒绝时）。 */
    fun markLoadingFinished() {
        _isLoading.value = false
    }

    /**
     * 执行一次完整扫描：更新歌曲列表与派生数据、刷新收藏 / 最近播放 /
     * 排除目录，并保证加载遮罩至少展示 [MIN_LOADING_MS] 毫秒。
     */
    private suspend fun performScan() {
        _isScanning.value = true
        try {
            val startedAt = SystemClock.elapsedRealtime()
            // 扫描在仓库内部的 Dispatchers.IO 上执行；结果不做持久化，
            // 仅保存在内存中供本会话使用。
            val songs = repository.scanSongs()
            _songs.value = songs
            updateDerived(songs)
            if (songs.isNotEmpty()) {
                val remaining = MIN_LOADING_MS - (SystemClock.elapsedRealtime() - startedAt)
                if (remaining > 0) delay(remaining)
            }
            refreshFavorites()
            refreshRecent()
            refreshExcludedFolders()
        } finally {
            _isScanning.value = false
            // 扫描是启动流程的终点：即使一首歌都没扫到，也在此结束加载。
            _isLoading.value = false
        }
    }

    /** 从数据库刷新收藏 ID 集合。 */
    fun refreshFavorites() {
        viewModelScope.launch {
            val ids = withContext(Dispatchers.IO) { repository.getFavoriteSongIds().toSet() }
            _favoriteIds.value = ids
        }
    }

    /** 从数据库刷新最近播放记录。 */
    fun refreshRecent() {
        viewModelScope.launch {
            val recent = withContext(Dispatchers.IO) { repository.getRecentSongs() }
            _recentRaw.value = recent
        }
    }

    /** 从数据库刷新排除目录列表。 */
    fun refreshExcludedFolders() {
        viewModelScope.launch {
            _excludedFolders.value = repository.getExcludedFolders()
        }
    }

    /** 新增一个排除目录，然后刷新目录列表并重新扫描。 */
    fun addExcludedFolder(path: String) {
        viewModelScope.launch {
            repository.addExcludedFolder(path)
            refreshExcludedFolders()
            refreshSongs()
        }
    }

    /** 移除一个排除目录（重新纳入扫描），然后刷新并重新扫描。 */
    fun removeExcludedFolder(path: String) {
        viewModelScope.launch {
            repository.removeExcludedFolder(path)
            refreshExcludedFolders()
            refreshSongs()
        }
    }

    /** 收藏 / 取消收藏指定歌曲，然后刷新收藏集合。 */
    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repository.toggleFavorite(song.id)
            refreshFavorites()
        }
    }

    /** 清空所有收藏，然后刷新收藏集合。 */
    fun clearFavorites() {
        viewModelScope.launch {
            repository.clearFavorites()
            refreshFavorites()
        }
    }

    /** 记录一次最近播放，然后刷新最近播放列表。 */
    fun markRecentPlay(song: Song) {
        viewModelScope.launch {
            repository.addRecentPlay(song)
            refreshRecent()
        }
    }

    /** 更新当前播放歌曲（由 Activity 在切歌时同步）。 */
    fun setCurrentSong(song: Song?) {
        _currentSong.value = song
    }

    /** 更新播放状态（由 Activity 轮询同步）。 */
    fun setIsPlaying(isPlaying: Boolean) {
        _isPlaying.value = isPlaying
    }

    /** 更新 UI 侧的播放队列副本。 */
    fun setQueue(queue: List<Song>) {
        _queue.value = queue
    }

    /** 在队列内把歌曲从 [fromIndex] 移动到 [toIndex]（越界忽略）。 */
    fun reorderQueue(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex || fromIndex !in _queue.value.indices || toIndex !in _queue.value.indices) return
        val newList = _queue.value.toMutableList()
        val item = newList.removeAt(fromIndex)
        newList.add(toIndex, item)
        _queue.value = newList
    }

    /** 按标题排序队列。 */
    fun sortQueueByTitle() {
        _queue.value = _queue.value.sortedBy { it.title }
    }

    /** 从队列中移除指定 ID 的歌曲（全部副本）。 */
    fun removeSongFromQueue(songId: Long) {
        _queue.value = _queue.value.filterNot { it.id == songId }
    }

    /** 更新播放进度与总时长（由 Activity 轮询同步）。 */
    fun setProgress(positionMs: Long, durationMs: Long) {
        _currentPositionMs.value = positionMs
        _durationMs.value = durationMs
    }

    /** 暴露封面管理器给 UI（提取封面 / 缓存位图）。 */
    fun getAlbumArtManager(): AlbumArtManager = albumArtManager

    /**
     * 从歌曲列表派生聚合数据：专辑列表、歌手列表和包含音乐的目录列表，
     * 全部使用中文 Collator 排序。
     */
    private suspend fun updateDerived(list: List<Song>) {
        val (albums, artists, musicFolders) = withContext(Dispatchers.Default) {
            val collator = Collator.getInstance(Locale.CHINA)
            val albumMap = list.groupBy { it.album }
            val albums = albumMap.map { (albumName, songsInAlbum) ->
                AlbumInfo(
                    name = albumName,
                    artist = songsInAlbum.firstOrNull()?.artist ?: "Unknown Artist",
                    count = songsInAlbum.size,
                    coverSong = songsInAlbum.first()
                )
            }.sortedWith { a, b -> collator.compare(a.name, b.name) }
            val artistMap = list.groupBy { it.artist }
            val artists = artistMap.map { (artistName, artistSongs) ->
                ArtistInfo(
                    name = artistName,
                    count = artistSongs.size
                )
            }.sortedWith { a, b -> collator.compare(a.name, b.name) }
            val folders = list
                .mapNotNull { song -> song.path.substringBeforeLast('/', "").takeIf { it.isNotBlank() } }
                .distinct()
                .sortedWith { a, b -> collator.compare(a, b) }
            Triple(albums, artists, folders)
        }
        _albums.value = albums
        _artists.value = artists
        _musicFolders.value = musicFolders
    }
}
