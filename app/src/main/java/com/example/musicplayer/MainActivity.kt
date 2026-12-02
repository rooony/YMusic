package com.example.musicplayer

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.AnimationDrawable
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musicplayer.data.Song
import com.example.musicplayer.service.MusicService
import com.example.musicplayer.ui.MusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Number of fixed header items (settings, now-playing card, tabs, search field,
 * progress slider, transport controls, list title) rendered above the list rows
 * in the main LazyColumn. List rows start at this index, which the
 * scroll-to-item logic relies on; keep in sync when adding/removing an
 * `item { ... }` block above the list content.
 */
private const val LIST_HEADER_ITEM_COUNT = 7

/**
 * Animates the scroll so the item at [index] ends up vertically centered in
 * the viewport. Replaces the old manual per-row offset/height tracking: the
 * item is first scrolled into view (which composes and measures it), then the
 * measured size is used for the centered adjustment.
 */
private suspend fun LazyListState.animateScrollToItemCentered(index: Int) {
    animateScrollToItem(index)
    val info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    val delta = info.offset - (viewport - info.size) / 2
    if (delta != 0) animateScrollBy(delta.toFloat())
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun YMusicScreen(
    songs: List<Song>,
    filteredSongs: List<Song>,
    albums: List<AlbumInfo>,
    artists: List<ArtistInfo>,
    currentSong: Song?,
    isPlaying: Boolean,
    favoriteIds: Set<Long>,
    favoriteSongs: List<Song>,
    recentSongs: List<Song>,
    searchText: String,
    excludedFolders: List<String>,
    musicFolders: List<String>,
    isDark: Boolean,
    queue: List<Song>,
    currentPositionMs: Long,
    durationMs: Long,
    playMode: PlayMode,
    playlists: List<Playlist>,
    volume: Float,
    autoPlay: Boolean,
    showAlbumArt: Boolean,
    showPath: Boolean,
    playingAnimationMode: String,
    showPlayingAnimation: Boolean,
    isScanning: Boolean,
    isLoading: Boolean,
    themeColor: Int,
    language: String,
    onToggleTheme: () -> Unit,
    onSetThemeColor: (Int) -> Unit,
    onSetVolume: (Float) -> Unit,
    onSetAutoPlay: (Boolean) -> Unit,
    onSetShowAlbumArt: (Boolean) -> Unit,
    onSetShowPath: (Boolean) -> Unit,
    onSetPlayingAnimationMode: (String) -> Unit,
    onSetShowPlayingAnimation: (Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onScanClick: () -> Unit,
    onAddExcludedFolder: (String) -> Unit,
    onRemoveExcludedFolder: (String) -> Unit,
    onSongClick: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onClearFavorites: () -> Unit,
    onAddToPlaylist: (String, Song) -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onSortQueue: () -> Unit,
    onRemoveFromQueue: (Long) -> Unit,
    onReorderQueue: (Int, Int) -> Unit,
    onPlayModeChange: (PlayMode) -> Unit,
    onLanguageChange: (String) -> Unit,
) {
    val isSearching = searchText.isNotBlank()

    var selectedTab by remember { mutableStateOf("all") }
    var selectedAlbum by remember { mutableStateOf<String?>(null) }
    var selectedArtist by remember { mutableStateOf<String?>(null) }
    var playlistNameInput by remember { mutableStateOf("") }
    var selectedPlaylistName by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showClearFavoritesDialog by remember { mutableStateOf(false) }
    var excludedExpanded by remember { mutableStateOf(false) }
    var musicFoldersExpanded by remember { mutableStateOf(true) }
    var localVolume by remember { mutableStateOf(volume) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var scrollToAlbum by remember { mutableStateOf<String?>(null) }
    var scrollToArtist by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(scrollToAlbum) {
        val albumName = scrollToAlbum ?: return@LaunchedEffect
        val index = LIST_HEADER_ITEM_COUNT + albums.indexOfFirst { it.name == albumName }
        if (index >= LIST_HEADER_ITEM_COUNT) {
            // Wait one frame so the album list is laid out before scrolling.
            withFrameNanos { }
            listState.animateScrollToItemCentered(index)
        }
        scrollToAlbum = null
    }

    LaunchedEffect(scrollToArtist) {
        val artistName = scrollToArtist ?: return@LaunchedEffect
        val index = LIST_HEADER_ITEM_COUNT + artists.indexOfFirst { it.name == artistName }
        if (index >= LIST_HEADER_ITEM_COUNT) {
            // Wait one frame so the artist list is laid out before scrolling.
            withFrameNanos { }
            listState.animateScrollToItemCentered(index)
        }
        scrollToArtist = null
    }

    val playingHighlight =
        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f)

    // Remember the derived list so frequent recompositions (e.g. the playback
    // progress updating every 500ms) do not re-run these filter/map allocations
    // on every frame while the user is scrolling.
    val listToShow = remember(
        isSearching,
        filteredSongs,
        selectedTab,
        selectedAlbum,
        selectedArtist,
        selectedPlaylistName,
        songs,
        favoriteSongs,
        recentSongs,
        queue,
        albums,
        artists,
        playlists
    ) {
        if (isSearching) {
            filteredSongs
        } else when (selectedTab) {
            "favorite" -> favoriteSongs
            "recent" -> recentSongs
            "album" -> {
                if (selectedAlbum == null) {
                    albums.map { album ->
                        Song(
                            id = -1L,
                            title = album.name,
                            artist = album.artist,
                            album = album.name,
                            duration = 0L,
                            uri = "",
                            path = ""
                        )
                    }
                } else {
                    songs.filter { it.album == selectedAlbum }
                }
            }

            "artist" -> {
                if (selectedArtist == null) {
                    artists.map { artist ->
                        Song(
                            id = -1L,
                            title = artist.name,
                            artist = artist.name,
                            album = "Artist",
                            duration = 0L,
                            uri = "",
                            path = ""
                        )
                    }
                } else {
                    songs.filter { it.artist == selectedArtist }
                }
            }

            "queue" -> queue
            "playlist" -> {
                if (selectedPlaylistName == null) {
                    songs
                } else {
                    val found = playlists.find { it.name == selectedPlaylistName }
                    val map = songs.associateBy { it.id }
                    found?.songs?.mapNotNull { map[it] } ?: emptyList()
                }
            }

            else -> filteredSongs
        }
    }

    val listTitle = if (isSearching) {
        if (language == LanguageManager.LANG_ZH) "搜索" else "Search"
    } else when (selectedTab) {
        "favorite" -> if (language == LanguageManager.LANG_ZH) "收藏" else "Favorites"
        "recent" -> if (language == LanguageManager.LANG_ZH) "最近" else "Recent"
        "album" -> selectedAlbum ?: if (language == LanguageManager.LANG_ZH) "专辑" else "Albums"
        "artist" -> selectedArtist ?: if (language == LanguageManager.LANG_ZH) "歌手" else "Artists"
        "queue" -> if (language == LanguageManager.LANG_ZH) "播放列表" else "Playlists"
        "playlist" -> selectedPlaylistName
            ?: if (language == LanguageManager.LANG_ZH) "播放列表" else "Playlists"

        else -> if (language == LanguageManager.LANG_ZH) "全部" else "All"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showAboutDialog = true }
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_king_one),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Y³Music",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Row {
                    ActionIconButton(
                        drawableRes = if (isDark) R.drawable.icon_night else R.drawable.icon_day,
                        contentDescription = if (isDark) {
                            if (language == LanguageManager.LANG_ZH) "切换到浅色" else "Switch to light"
                        } else {
                            if (language == LanguageManager.LANG_ZH) "切换到深色" else "Switch to dark"
                        },
                        onClick = onToggleTheme,
                        iconSize = if (isDark) 20.dp else 24.dp,
                        iconTint = Color.White
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    ActionIconButton(
                        drawableRes = R.drawable.icon_scan_new,
                        contentDescription = if (language == LanguageManager.LANG_ZH) "扫描" else "Scan",
                        onClick = onScanClick,
                        iconSize = 30.dp,
                        iconTint = Color.White
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    ActionIconButton(
                        drawableRes = R.drawable.icon_settings,
                        contentDescription = if (language == LanguageManager.LANG_ZH) "设置" else "Settings",
                        onClick = {
                            showSettings = !showSettings
                            // Scroll the list back to the very top so the settings
                            // panel is visible when it is opened.
                            if (showSettings) {
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                        },
                        iconSize = 24.dp,
                        iconTint = Color.White
                    )
                }
            }

            if (showAboutDialog) {
                AlertDialog(
                    onDismissRequest = { showAboutDialog = false },
                    text = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Y³Music by R_Y\r\n\r\nPower by Android & Github & AI coding",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = { showAboutDialog = false }) {
                                Text(if (language == LanguageManager.LANG_ZH) "确定" else "OK")
                            }
                        }
                    }
                )
            }

            if (showClearFavoritesDialog) {
                AlertDialog(
                    onDismissRequest = { showClearFavoritesDialog = false },
                    title = {
                        Text(if (language == LanguageManager.LANG_ZH) "清空收藏" else "Clear favorites")
                    },
                    text = {
                        Text(
                            if (language == LanguageManager.LANG_ZH) {
                                "确定要删除全部已收藏歌曲吗？"
                            } else {
                                "Remove all favorite songs?"
                            }
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onClearFavorites()
                                showClearFavoritesDialog = false
                            }
                        ) {
                            Text(if (language == LanguageManager.LANG_ZH) "删除" else "Remove")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearFavoritesDialog = false }) {
                            Text(if (language == LanguageManager.LANG_ZH) "取消" else "Cancel")
                        }
                    }
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item {
                    if (showSettings) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(
                                    color = if (isDark) Color(0xFF1F1F1F) else Color(0xFFF0F0F0),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(16.dp)
                        ) {
                            Text(if (language == LanguageManager.LANG_ZH) "音量" else "Volume")
                            Slider(
                                value = localVolume,
                                onValueChange = {
                                    localVolume = it
                                    onSetVolume(it)
                                },
                                thumb = { SliderImageThumb() }
                            )

                            Text(if (language == LanguageManager.LANG_ZH) "自动播放" else "Auto play")
                            Button(onClick = { onSetAutoPlay(!autoPlay) }) {
                                Text(
                                    if (autoPlay) {
                                        if (language == LanguageManager.LANG_ZH) "关闭自动播放" else "Turn off autoplay"
                                    } else {
                                        if (language == LanguageManager.LANG_ZH) "开启自动播放" else "Turn on autoplay"
                                    }
                                )
                            }

                            Text(if (language == LanguageManager.LANG_ZH) "专辑图片" else "Album art")
                            Button(onClick = { onSetShowAlbumArt(!showAlbumArt) }) {
                                Text(
                                    if (showAlbumArt) {
                                        if (language == LanguageManager.LANG_ZH) "隐藏专辑图片" else "Hide album art"
                                    } else {
                                        if (language == LanguageManager.LANG_ZH) "显示专辑图片" else "Show album art"
                                    }
                                )
                            }

                            Text(if (language == LanguageManager.LANG_ZH) "歌曲路径" else "Song path")
                            Button(onClick = { onSetShowPath(!showPath) }) {
                                Text(
                                    if (showPath) {
                                        if (language == LanguageManager.LANG_ZH) "隐藏歌曲路径" else "Hide song path"
                                    } else {
                                        if (language == LanguageManager.LANG_ZH) "显示歌曲路径" else "Show song path"
                                    }
                                )
                            }

                            Text(if (language == LanguageManager.LANG_ZH) "播放动画" else "Playing animation")
                            Button(
                                onClick = {
                                    onSetPlayingAnimationMode(
                                        if (playingAnimationMode == "gif") "frame" else "gif"
                                    )
                                }
                            ) {
                                Text(
                                    if (playingAnimationMode == "gif") {
                                        if (language == LanguageManager.LANG_ZH) "当前：GIF（点击切换为帧动画）" else "Current: GIF (tap for frame animation)"
                                    } else {
                                        if (language == LanguageManager.LANG_ZH) "当前：帧动画（点击切换为GIF）" else "Current: frame animation (tap for GIF)"
                                    }
                                )
                            }

                            Text(if (language == LanguageManager.LANG_ZH) "动画显示" else "Show animation")
                            Button(onClick = { onSetShowPlayingAnimation(!showPlayingAnimation) }) {
                                Text(
                                    if (showPlayingAnimation) {
                                        if (language == LanguageManager.LANG_ZH) "隐藏动画" else "Hide animation"
                                    } else {
                                        if (language == LanguageManager.LANG_ZH) "显示动画" else "Show animation"
                                    }
                                )
                            }

                            Text(if (language == LanguageManager.LANG_ZH) "主题色" else "Theme color")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf(
                                    0xFFEF4444.toInt(),
                                    0xFF4F46E5.toInt(),
                                    0xFF06B6D4.toInt(),
                                    0xFF10B981.toInt(),
                                    0xFFF59E0B.toInt()
                                ).forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .background(Color(color), RoundedCornerShape(6.dp))
                                            .padding(12.dp)
                                            .clickable { onSetThemeColor(color) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(onClick = { onLanguageChange(LanguageManager.LANG_ZH) }) {
                                    Text(
                                        "中文"
                                    )
                                }
                                Button(onClick = { onLanguageChange(LanguageManager.LANG_EN) }) {
                                    Text(
                                        "English"
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { musicFoldersExpanded = !musicFoldersExpanded },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = (if (musicFoldersExpanded) "▼ " else "▶ ") +
                                            if (language == LanguageManager.LANG_ZH) "音乐目录" else "Music folders",
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (musicFoldersExpanded) {
                                if (musicFolders.isEmpty()) {
                                    Text(
                                        if (language == LanguageManager.LANG_ZH) "暂无音乐目录" else "No music folders"
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                    ) {
                                        musicFolders.forEach { folder ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = folder,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = 8.dp)
                                                )
                                                ActionIconButton(
                                                    drawableRes = R.drawable.icon_remove,
                                                    contentDescription = if (language == LanguageManager.LANG_ZH) "删除" else "Remove",
                                                    onClick = { onAddExcludedFolder(folder) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { excludedExpanded = !excludedExpanded },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = (if (excludedExpanded) "▼ " else "▶ ") +
                                            if (language == LanguageManager.LANG_ZH) "已排除目录" else "Excluded folders",
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (excludedExpanded) {
                                if (excludedFolders.isEmpty()) {
                                    Text(
                                        if (language == LanguageManager.LANG_ZH) "暂无已排除目录" else "No excluded folders"
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                    ) {
                                        excludedFolders.forEach { folder ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = folder,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = 8.dp)
                                                )
                                                ActionIconButton(
                                                    drawableRes = R.drawable.icon_add,
                                                    iconSize = 18.dp,
                                                    contentDescription = if (language == LanguageManager.LANG_ZH) "添加" else "Add",
                                                    onClick = { onRemoveExcludedFolder(folder) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 8.dp)
                            .background(
                                color = if (isDark) Color(0xFF1F1F1F) else Color(0xFFF0F0F0),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Album art of the currently playing song.
                            currentSong?.let { song ->
                                SongAlbumArt(song = song, size = 48.dp, logoAsPlaceholder = true)
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentSong?.title
                                        ?: if (language == LanguageManager.LANG_ZH) "未播放" else "Not playing",
                                    color = if (isDark) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentSong?.artist
                                        ?: if (language == LanguageManager.LANG_ZH) "请选择一首歌" else "Select a song",
                                    color = if (isDark) Color(0xFFBDBDBD) else Color(0xFF555555),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (currentSong != null && showPlayingAnimation) {
                                if (playingAnimationMode == "gif") {
                                    PlayingGifAnimation(
                                        isPlaying = isPlaying,
                                        modifier = Modifier.size(36.dp)
                                    )
                                } else {
                                    PlayingFrameAnimation(
                                        isPlaying = isPlaying,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        // Bitrate and file type of the current song, at the card bottom.
                        currentSong?.let { song ->
                            val audioMeta by produceState<AudioMeta?>(
                                initialValue = null,
                                song.id,
                                song.path
                            ) {
                                value = AudioMetaLoader.load(song)
                            }
                            audioMeta?.let { meta ->
                                Text(
                                    text = meta.format +
                                            (meta.bitrateKbps?.let { " · $it kbps" } ?: ""),
                                    fontSize = 12.sp,
                                    // Match the line box to the font size; otherwise the
                                    // inherited 24sp line height adds ~6dp of whitespace
                                    // below the glyphs and the text sits farther from the
                                    // card bottom than the album art does from the top.
                                    lineHeight = 12.sp,
                                    color = if (isDark) Color(0xFFBDBDBD) else Color(0xFF555555),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TabButton(
                            text = if (language == LanguageManager.LANG_ZH) "全部" else "All",
                            selected = selectedTab == "all",
                            onClick = { selectedTab = "all"; onSearchChange("") }
                        )
                        TabButton(
                            text = if (language == LanguageManager.LANG_ZH) "收藏" else "Favorites",
                            selected = selectedTab == "favorite",
                            onClick = { selectedTab = "favorite"; onSearchChange("") }
                        )
                        TabButton(
                            text = if (language == LanguageManager.LANG_ZH) "专辑" else "Albums",
                            selected = selectedTab == "album",
                            onClick = {
                                selectedTab = "album"; selectedAlbum = null; onSearchChange(
                                ""
                            )
                            }
                        )
                        TabButton(
                            text = if (language == LanguageManager.LANG_ZH) "歌手" else "Artists",
                            selected = selectedTab == "artist",
                            onClick = {
                                selectedTab = "artist"; selectedArtist = null; onSearchChange("")
                            }
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = onSearchChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(if (language == LanguageManager.LANG_ZH) "搜索歌曲 / 歌手 / 专辑" else "Search song / artist / album") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }

                item {
                    if (currentSong != null) {
                        ProgressSlider(
                            positionMs = currentPositionMs,
                            durationMs = durationMs,
                            onSeek = onSeek,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ActionIconButton(
                                drawableRes = R.drawable.icon_pre_normal,
                                pressedDrawableRes = R.drawable.icon_pre_pressed,
                                contentDescription = if (language == LanguageManager.LANG_ZH) "上一首" else "Previous",
                                onClick = onPreviousClick,
                                buttonSize = 48.dp,
                                iconSize = 48.dp
                            )
                            ActionIconButton(
                                drawableRes = if (isPlaying) R.drawable.icon_pause_normal else R.drawable.icon_play_normal,
                                pressedDrawableRes = if (isPlaying) R.drawable.icon_pause_pressed else R.drawable.icon_play_pressed,
                                contentDescription = if (language == LanguageManager.LANG_ZH) {
                                    if (isPlaying) "暂停" else "播放"
                                } else {
                                    if (isPlaying) "Pause" else "Play"
                                },
                                onClick = onPlayPauseClick,
                                buttonSize = 56.dp,
                                iconSize = 48.dp
                            )
                            ActionIconButton(
                                drawableRes = R.drawable.icon_next_normal,
                                pressedDrawableRes = R.drawable.icon_next_pressed,
                                contentDescription = if (language == LanguageManager.LANG_ZH) "下一首" else "Next",
                                onClick = onNextClick,
                                buttonSize = 48.dp,
                                iconSize = 48.dp
                            )
                        }
                        ActionIconButton(
                            drawableRes = when (playMode) {
                                PlayMode.LIST_LOOP -> R.drawable.icon_mode_list_loop_normal
                                PlayMode.SHUFFLE -> R.drawable.icon_mode_shuffle_normal
                                PlayMode.SINGLE_LOOP -> R.drawable.icon_mode_single_loop_normal
                            },
                            pressedDrawableRes = when (playMode) {
                                PlayMode.LIST_LOOP -> R.drawable.icon_mode_list_loop_pressed
                                PlayMode.SHUFFLE -> R.drawable.icon_mode_shuffle_pressed
                                PlayMode.SINGLE_LOOP -> R.drawable.icon_mode_single_loop_pressed
                            },
                            contentDescription = when (playMode) {
                                PlayMode.LIST_LOOP -> if (language == LanguageManager.LANG_ZH) "列表循环" else "List loop"
                                PlayMode.SHUFFLE -> if (language == LanguageManager.LANG_ZH) "随机" else "Shuffle"
                                PlayMode.SINGLE_LOOP -> if (language == LanguageManager.LANG_ZH) "单曲" else "Single loop"
                            },
                            onClick = {
                                val next = when (playMode) {
                                    PlayMode.LIST_LOOP -> PlayMode.SHUFFLE
                                    PlayMode.SHUFFLE -> PlayMode.SINGLE_LOOP
                                    PlayMode.SINGLE_LOOP -> PlayMode.LIST_LOOP
                                }
                                onPlayModeChange(next)
                            },
                            buttonSize = 24.dp,
                            iconSize = 16.dp,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                        ActionIconButton(
                            drawableRes = R.drawable.icon_playing_list,
                            contentDescription = if (language == LanguageManager.LANG_ZH) "当前播放" else "Queue",
                            onClick = {
                                selectedTab = if (queue.isEmpty()) "all" else "queue"
                                onSearchChange("")
                            },
                            buttonSize = 24.dp,
                            iconSize = 16.dp,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isBackableDetail = !isSearching && (
                                (selectedTab == "album" && selectedAlbum != null) ||
                                        (selectedTab == "artist" && selectedArtist != null)
                                )
                        Text(
                            text = if (isBackableDetail) {
                                "← $listTitle (${listToShow.size})"
                            } else {
                                "$listTitle (${listToShow.size})"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = isBackableDetail) {
                                    if (selectedTab == "album") {
                                        scrollToAlbum = selectedAlbum
                                        selectedAlbum = null
                                    } else if (selectedTab == "artist") {
                                        scrollToArtist = selectedArtist
                                        selectedArtist = null
                                    }
                                },
                            fontWeight = FontWeight.Bold
                        )
                        if (!isSearching && selectedTab == "favorite" && favoriteIds.isNotEmpty()) {
                            TextButton(onClick = { showClearFavoritesDialog = true }) {
                                Text(
                                    if (language == LanguageManager.LANG_ZH) "清空收藏" else "Clear favorites"
                                )
                            }
                        }
                    }
                }

                when {
                    !isSearching && selectedTab == "playlist" -> {
                        if (playlists.isEmpty()) {
                            item {
                                Text(if (language == LanguageManager.LANG_ZH) "暂无歌单" else "No playlists yet")
                            }
                        } else {
                            items(playlists, key = { it.name }) { playlist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { selectedPlaylistName = playlist.name },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(playlist.name)
                                    ActionIconButton(
                                        drawableRes = R.drawable.icon_remove,
                                        contentDescription = if (language == LanguageManager.LANG_ZH) "删除" else "Delete",
                                        onClick = { onDeletePlaylist(playlist.name) }
                                    )
                                }
                            }
                        }
                    }

                    !isSearching && selectedTab == "album" && selectedAlbum == null -> {
                        items(albums, key = { it.name }) { album ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clickable { selectedAlbum = album.name },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(album.name)
                                    Text(album.artist)
                                }
                                Text("${album.count} ${if (language == LanguageManager.LANG_ZH) "首" else "songs"}")
                            }
                        }
                    }

                    !isSearching && selectedTab == "artist" && selectedArtist == null -> {
                        items(artists, key = { it.name }) { artist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clickable { selectedArtist = artist.name },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(artist.name)
                                Text("${artist.count} ${if (language == LanguageManager.LANG_ZH) "首" else "tracks"}")
                            }
                        }
                    }

                    !isSearching && selectedTab == "queue" -> {
                        if (queue.isEmpty()) {
                            item {
                                Text(if (language == LanguageManager.LANG_ZH) "暂无播放列表" else "Queue is empty")
                            }
                        } else {
                            // The queue may contain the same song more than once, so the key
                            // also uses the item position to stay unique.
                            itemsIndexed(
                                queue,
                                key = { index, song -> "q$index-${song.id}" }) { _, song ->
                                SongRow(
                                    song = song,
                                    isPlaying = song.id == currentSong?.id,
                                    isDark = isDark,
                                    language = language,
                                    showPath = showPath,
                                    showAlbumArt = showAlbumArt,
                                    isFavorite = favoriteIds.contains(song.id),
                                    playingHighlight = playingHighlight,
                                    addToPlaylistName = null,
                                    onSongClick = { onSongClick(song, listToShow) },
                                    onToggleFavorite = { onToggleFavorite(song) }
                                )
                            }
                        }
                    }

                    else -> {
                        items(
                            listToShow,
                            key = { song ->
                                // Fake "open album/artist" rows use the id -1; give them a
                                // stable key that cannot collide with real song ids.
                                if (song.id == -1L) "fake-${song.title}-${song.album}" else song.id
                            }
                        ) { song ->
                            if (song.id == -1L) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable {
                                            if (selectedTab == "album") selectedAlbum = song.album
                                            if (selectedTab == "artist") selectedArtist =
                                                song.artist
                                        },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(song.title)
                                        Text(song.artist)
                                    }
                                    Text(if (language == LanguageManager.LANG_ZH) "查看" else "Open")
                                }
                            } else {
                                SongRow(
                                    song = song,
                                    isPlaying = song.id == currentSong?.id,
                                    isDark = isDark,
                                    language = language,
                                    showPath = showPath,
                                    showAlbumArt = showAlbumArt,
                                    isFavorite = favoriteIds.contains(song.id),
                                    playingHighlight = playingHighlight,
                                    addToPlaylistName = selectedPlaylistName,
                                    onSongClick = { onSongClick(song, listToShow) },
                                    onToggleFavorite = { onToggleFavorite(song) },
                                    onAddToPlaylist = {
                                        onAddToPlaylist(
                                            selectedPlaylistName!!,
                                            song
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == "all" || selectedTab == "favorite" || selectedTab == "queue") {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        currentSong?.let { song ->
                            val index = LIST_HEADER_ITEM_COUNT +
                                    listToShow.indexOfFirst { it.id == song.id }
                            if (index >= LIST_HEADER_ITEM_COUNT) {
                                val isVisible = listState.layoutInfo.visibleItemsInfo
                                    .any { it.index == index }
                                if (!isVisible) {
                                    scope.launch { listState.animateScrollToItemCentered(index) }
                                }
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(36.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_location),
                        contentDescription = if (language == LanguageManager.LANG_ZH) {
                            "定位到正在播放"
                        } else {
                            "Scroll to playing"
                        },
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(36.dp),
                    )
                }
                FloatingActionButton(
                    onClick = {
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(36.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_up),
                        contentDescription = if (language == LanguageManager.LANG_ZH) {
                            "回到顶部"
                        } else {
                            "Scroll to top"
                        },
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        if ((selectedTab == "album" && selectedAlbum == null) ||
            (selectedTab == "artist" && selectedArtist == null)
        ) {
            FloatingActionButton(
                onClick = {
                    scope.launch { listState.animateScrollToItem(0) }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .size(36.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_up),
                    contentDescription = if (language == LanguageManager.LANG_ZH) {
                        "回到顶部"
                    } else {
                        "Scroll to top"
                    },
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        if (isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_loading),
                        contentDescription = if (language == LanguageManager.LANG_ZH) "加载中" else "Loading",
                        modifier = Modifier
                            .size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(0.dp))
                    Text(
                        text = if (language == LanguageManager.LANG_ZH) "扫描中..." else "Scanning...",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.icon_loading),
                        contentDescription = if (language == LanguageManager.LANG_ZH) "加载中" else "Loading",
                        modifier = Modifier.size(120.dp)
                    )
                    Text(
                        text = if (language == LanguageManager.LANG_ZH) "加载中..." else "Loading...",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SongRow(
    song: Song,
    isPlaying: Boolean,
    isDark: Boolean,
    language: String,
    showPath: Boolean,
    showAlbumArt: Boolean,
    isFavorite: Boolean,
    playingHighlight: Color,
    addToPlaylistName: String?,
    onSongClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isPlaying) playingHighlight else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
                .clickable { onSongClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showAlbumArt) {
                SongAlbumArt(song = song, size = 48.dp)
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = song.title,
                    color = if (isPlaying) MaterialTheme.colorScheme.primary else Color.Unspecified,
                    fontWeight = FontWeight.Bold
                )
                Text(song.artist)
                if (showPath) {
                    Text(
                        text = song.path,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color(0xFFBDBDBD) else Color(0xFF555555)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (song.duration > 0L) {
                Text(formatDuration(song.duration))
            }

            if (addToPlaylistName != null) {
                Button(onClick = onAddToPlaylist) {
                    Text(if (language == LanguageManager.LANG_ZH) "加入歌单" else "Add")
                }
            }

            Spacer(modifier = Modifier.width(3.dp))
            ActionIconButton(
                drawableRes = if (isFavorite) {
                    R.drawable.icon_add_favorite
                } else {
                    R.drawable.icon_delete_favorite
                },
                contentDescription = when {
                    isFavorite && language == LanguageManager.LANG_ZH -> "取消收藏"
                    isFavorite -> "Remove from favorites"
                    language == LanguageManager.LANG_ZH -> "收藏"
                    else -> "Add to favorites"
                },
                onClick = onToggleFavorite,
                buttonSize = 40.dp,
                iconSize = 40.dp,
                iconTint = if (isFavorite) Color.Red else (if (isDark) Color.Red else Color.Red),
                containerColor = Color.Transparent
            )
        }
    }
}

@Composable
private fun SongAlbumArt(
    song: Song,
    size: Dp = 48.dp,
    logoAsPlaceholder: Boolean = false
) {
    val context = LocalContext.current
    val targetSizePx = with(LocalDensity.current) { size.roundToPx() }
    val artwork by produceState<Bitmap?>(
        initialValue = null,
        song.id,
        song.uri,
        song.albumArtUri
    ) {
        value = AlbumArtLoader.load(context, song, targetSizePx)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = artwork
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = song.album,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (logoAsPlaceholder) {
            // App logo as the default image when the song has no artwork.
            Image(
                painter = painterResource(R.drawable.logo_new_11),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = "♪",
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * How long the slider keeps showing the seek target after the user releases
 * the drag, waiting for the 500ms position poll to catch up, before falling
 * back to the reported playback position.
 */
private const val SEEK_HOLD_MAX_MS = 1500L

/**
 * Playback progress slider: a slider plus the elapsed / total time labels.
 * While the user is dragging, the thumb and the elapsed label follow the
 * finger from a local fraction and [onSeek] is invoked once, on release,
 * instead of firing a real seek on every drag tick.
 *
 * After release the slider keeps showing the seek target until the reported
 * [positionMs] changes from its pre-seek value (the poll now reflects the
 * seek), or [SEEK_HOLD_MAX_MS] elapses, so the thumb never flashes back to
 * the stale pre-seek position.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgressSlider(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf(0f) }
    // Seek target held on screen after release, plus the position reported
    // at the moment of release, used to detect that the poll caught up.
    var seekHoldMs by remember { mutableStateOf<Long?>(null) }
    var positionBeforeSeekMs by remember { mutableStateOf(0L) }
    val latestPositionMs by rememberUpdatedState(positionMs)

    LaunchedEffect(seekHoldMs) {
        val holdMs = seekHoldMs ?: return@LaunchedEffect
        var waited = 0L
        while (waited < SEEK_HOLD_MAX_MS) {
            delay(100L)
            waited += 100L
            if (latestPositionMs != positionBeforeSeekMs) break
        }
        if (seekHoldMs == holdMs) seekHoldMs = null
    }

    val holdMs = seekHoldMs
    val displayMs = when {
        dragging -> (dragFraction * durationMs).toLong()
        holdMs != null -> holdMs
        else -> positionMs
    }
    val sliderValue = if (durationMs > 0L) displayMs.toFloat() / durationMs else 0f

    Column(modifier = modifier) {
        Slider(
            value = sliderValue,
            onValueChange = {
                dragFraction = it
                dragging = true
            },
            onValueChangeFinished = {
                dragging = false
                val targetMs = (dragFraction * durationMs).toLong()
                if (durationMs > 0L) {
                    positionBeforeSeekMs = positionMs
                    seekHoldMs = targetMs
                }
                onSeek(targetMs)
            },
            thumb = { SliderImageThumb() }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatDuration(displayMs))
            Text(formatDuration(durationMs))
        }
    }
}

@Composable
private fun SliderImageThumb(
    thumbSize: Dp = 28.dp
) {
    Image(
        painter = painterResource(R.drawable.icon_thumb),
        contentDescription = null,
        modifier = Modifier
            .width(8.dp)
            .height(20.dp),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
    )
}

@Composable
private fun ActionIconButton(
    drawableRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 40.dp,
    iconSize: Dp = 24.dp,
    iconTint: Color? = null,
    pressedDrawableRes: Int? = null,
    containerColor: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val iconRes = if (pressed && pressedDrawableRes != null) pressedDrawableRes else drawableRes
    val focusManager = LocalFocusManager.current
    Button(
        onClick = {
            focusManager.clearFocus()
            onClick()
        },
        modifier = modifier.size(buttonSize),
        contentPadding = PaddingValues(0.dp),
        interactionSource = interactionSource,
        colors = if (containerColor != null) {
            ButtonDefaults.buttonColors(containerColor = containerColor)
        } else {
            ButtonDefaults.buttonColors()
        }
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            colorFilter = iconTint?.let { ColorFilter.tint(it) }
        )
    }
}

@Composable
private fun PlayingFrameAnimation(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val themeColor = MaterialTheme.colorScheme.primary
    AndroidView(
        modifier = modifier,
        factory = { context ->
            ImageView(context).apply {
                setImageResource(R.drawable.frame_anim_playing)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
        },
        update = { imageView ->
            val anim = imageView.drawable as? AnimationDrawable
            if (isPlaying) {
                if (anim != null && !anim.isRunning) {
                    anim.start()
                }
            } else {
                anim?.stop()
            }
            imageView.colorFilter = PorterDuffColorFilter(
                themeColor.toArgb(),
                PorterDuff.Mode.SRC_IN
            )
        }
    )
}

@Composable
private fun PlayingGifAnimation(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        PlayingFrameAnimation(isPlaying = isPlaying, modifier = modifier)
        return
    }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            ImageView(context).apply {
                val source = ImageDecoder.createSource(context.assets, "icon_anim_playing.gif")
                val drawable = ImageDecoder.decodeDrawable(source)
                setImageDrawable(drawable)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
        },
        update = { imageView ->
            val anim = imageView.drawable as? AnimatedImageDrawable
            if (isPlaying) {
                if (anim != null && !anim.isRunning) {
                    anim.start()
                }
            } else {
                anim?.stop()
            }
        }
    )
}

@Composable
private fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    Button(
        onClick = {
            focusManager.clearFocus()
            onClick()
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    ) {
        Text(
            text = text,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format("%02d:%02d", minutes, seconds)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MusicViewModel by viewModels()

    private var musicService: MusicService? = null
    private var isBound = false
    private var pendingServiceAction: ((MusicService) -> Unit)? = null

    private val requiredAudioPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                viewModel.initialize()
            } else {
                // Without the permission no songs can ever load; end the loading
                // gate instead of leaving the overlay up forever.
                viewModel.markLoadingFinished()
            }
        }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? MusicService.LocalBinder ?: return
            val connected = binder.getService()
            musicService = connected
            connected.setPlayMode(viewModel.playMode.value)
            pendingServiceAction?.invoke(connected)
            pendingServiceAction = null
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            musicService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageManager.apply(this)

        if (hasAudioPermission()) {
            viewModel.initialize()
        } else {
            permissionLauncher.launch(requiredAudioPermission)
        }
        viewModel.refreshFavorites()
        viewModel.refreshRecent()

        setContent {
            val songs by viewModel.songs.collectAsStateWithLifecycle()
            val filteredSongs by viewModel.filteredSongs.collectAsStateWithLifecycle()
            val albums by viewModel.albums.collectAsStateWithLifecycle()
            val artists by viewModel.artists.collectAsStateWithLifecycle()
            val currentSong by viewModel.currentSong.collectAsStateWithLifecycle()
            val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
            val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()
            val recentSongs by viewModel.recentSongs.collectAsStateWithLifecycle()
            val searchText by viewModel.searchText.collectAsStateWithLifecycle()
            val excludedFolders by viewModel.excludedFolders.collectAsStateWithLifecycle()
            val musicFolders by viewModel.musicFolders.collectAsStateWithLifecycle()
            val pendingServiceRestore by viewModel.pendingServiceRestore.collectAsStateWithLifecycle()
            val isDark by viewModel.isDark.collectAsStateWithLifecycle()
            val queue by viewModel.queue.collectAsStateWithLifecycle()
            val currentPositionMs by viewModel.currentPositionMs.collectAsStateWithLifecycle()
            val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()
            val playMode by viewModel.playMode.collectAsStateWithLifecycle()
            val playlists by viewModel.playlists.collectAsStateWithLifecycle()
            val volume by viewModel.volume.collectAsStateWithLifecycle()
            val autoPlay by viewModel.autoPlay.collectAsStateWithLifecycle()
            val themeColor by viewModel.themeColor.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val showAlbumArt by viewModel.showAlbumArt.collectAsStateWithLifecycle()
            val showPath by viewModel.showPath.collectAsStateWithLifecycle()
            val playingAnimationMode by viewModel.playingAnimationMode.collectAsStateWithLifecycle()
            val showPlayingAnimation by viewModel.showPlayingAnimation.collectAsStateWithLifecycle()
            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
            val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
            val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()

            // Keep the loading overlay visible until the songs list has actually been
            // loaded from the database and rendered, not just when the data arrives.
            var loadingVisible by remember { mutableStateOf(true) }
            LaunchedEffect(isLoading) {
                if (!isLoading) {
                    withFrameNanos { }
                    loadingVisible = false
                }
            }

            // Push the restored queue + current song into the playback service
            // without starting playback, so the play button can resume it.
            LaunchedEffect(pendingServiceRestore) {
                val restore = pendingServiceRestore ?: return@LaunchedEffect
                withService { service ->
                    service.restoreQueuePaused(restore.queue, restore.songId, restore.positionMs)
                }
            }

            val colorScheme = if (isDark) {
                darkColorScheme(primary = Color(themeColor))
            } else {
                lightColorScheme(primary = Color(themeColor))
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    YMusicScreen(
                        songs = songs,
                        filteredSongs = filteredSongs,
                        albums = albums,
                        artists = artists,
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        favoriteIds = favoriteIds,
                        favoriteSongs = favoriteSongs,
                        recentSongs = recentSongs,
                        searchText = searchText,
                        excludedFolders = excludedFolders,
                        musicFolders = musicFolders,
                        isDark = isDark,
                        queue = queue,
                        currentPositionMs = currentPositionMs,
                        durationMs = durationMs,
                        playMode = playMode,
                        playlists = playlists,
                        volume = volume,
                        autoPlay = autoPlay,
                        showAlbumArt = showAlbumArt,
                        showPath = showPath,
                        playingAnimationMode = playingAnimationMode,
                        showPlayingAnimation = showPlayingAnimation,
                        isScanning = isScanning,
                        isLoading = loadingVisible,
                        themeColor = themeColor,
                        language = language,
                        onToggleTheme = { viewModel.toggleTheme() },
                        onSetThemeColor = { viewModel.setThemeColor(it) },
                        onSetVolume = {
                            viewModel.setVolume(it)
                            withService { service -> service.setVolume(it) }
                        },
                        onSetAutoPlay = { viewModel.setAutoPlay(it) },
                        onSetShowAlbumArt = { viewModel.setShowAlbumArt(it) },
                        onSetShowPath = { viewModel.setShowPath(it) },
                        onSetPlayingAnimationMode = { viewModel.setPlayingAnimationMode(it) },
                        onSetShowPlayingAnimation = { viewModel.setShowPlayingAnimation(it) },
                        onSearchChange = { viewModel.setSearchText(it) },
                        onScanClick = {
                            if (hasAudioPermission()) {
                                viewModel.refreshSongs()
                            } else {
                                permissionLauncher.launch(requiredAudioPermission)
                            }
                        },
                        onAddExcludedFolder = { viewModel.addExcludedFolder(it) },
                        onRemoveExcludedFolder = { viewModel.removeExcludedFolder(it) },
                        onSongClick = { song, list -> playSong(song, list) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onClearFavorites = { viewModel.clearFavorites() },
                        onAddToPlaylist = { name, song -> viewModel.addSongToPlaylist(name, song) },
                        onPlayPauseClick = {
                            val song = currentSong
                            if (song == null) {
                                if (songs.isNotEmpty()) {
                                    playSong(songs.random(), songs)
                                }
                            } else {
                                withService { service ->
                                    if (service.getQueue().isEmpty()) {
                                        val targetQueue = queue.ifEmpty { listOf(song) }
                                        service.restoreQueuePaused(
                                            targetQueue,
                                            song.id,
                                            viewModel.restorePlaybackState().second
                                        )
                                    }
                                    service.togglePlayPause()
                                    viewModel.setIsPlaying(service.isPlaying())
                                }
                            }
                        },
                        onNextClick = {
                            withService { service ->
                                service.playNext()
                                val next = service.getCurrentSong()
                                viewModel.setCurrentSong(next)
                                viewModel.setIsPlaying(true)
                                next?.let { viewModel.markRecentPlay(it) }
                            }
                        },
                        onPreviousClick = {
                            withService { service ->
                                service.playPrevious()
                                val previous = service.getCurrentSong()
                                viewModel.setCurrentSong(previous)
                                viewModel.setIsPlaying(true)
                                previous?.let { viewModel.markRecentPlay(it) }
                            }
                        },
                        onSeek = { position -> withService { it.seekTo(position) } },
                        onCreatePlaylist = { name -> viewModel.createPlaylist(name, emptyList()) },
                        onDeletePlaylist = { viewModel.deletePlaylist(it) },
                        onSortQueue = { viewModel.sortQueueByTitle() },
                        onRemoveFromQueue = { viewModel.removeSongFromQueue(it) },
                        onReorderQueue = { from, to -> viewModel.reorderQueue(from, to) },
                        onPlayModeChange = { mode ->
                            viewModel.setPlayMode(mode)
                            withService { it.setPlayMode(mode) }
                        },
                        onLanguageChange = { viewModel.setLanguage(it) }
                    )
                }
            }

            LaunchedEffect(Unit) {
                while (true) {
                    musicService?.let { service ->
                        val position = service.getCurrentPositionMs().coerceAtLeast(0L)
                        val duration = service.getDurationMs().coerceAtLeast(0L)
                        viewModel.setProgress(position, duration)
                        val playing = service.getCurrentSong()
                        if (playing != null && playing.id != viewModel.currentSong.value?.id) {
                            viewModel.setCurrentSong(playing)
                        }
                        viewModel.setIsPlaying(service.isPlaying())
                    }
                    delay(500L)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        bindMusicService()
    }

    override fun onStop() {
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
        musicService = null
        super.onStop()
    }

    private fun bindMusicService() {
        if (isBound) return
        val intent = Intent(this, MusicService::class.java)
        ContextCompat.startForegroundService(this, intent)
        isBound = bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            requiredAudioPermission
        ) == PackageManager.PERMISSION_GRANTED

    private fun withService(action: (MusicService) -> Unit) {
        val service = musicService
        if (service != null) {
            action(service)
        } else {
            pendingServiceAction = action
            bindMusicService()
        }
    }

    private fun playSong(song: Song, list: List<Song>) {
        if (song.id < 0L) return
        val index = list.indexOfFirst { it.id == song.id }
        if (index < 0) return

        // If this very song is already playing, do nothing instead of restarting
        // playback from the beginning (no matter which list it was clicked in).
        if (viewModel.isPlaying.value && viewModel.currentSong.value?.id == song.id) return

        viewModel.setQueue(list)
        viewModel.setCurrentSong(song)
        viewModel.markRecentPlay(song)
        withService { it.setQueue(list, index) }
    }
}
