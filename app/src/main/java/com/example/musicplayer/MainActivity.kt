package com.example.musicplayer

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentName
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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Brush.Companion.radialGradient
import androidx.compose.ui.graphics.Brush.Companion.sweepGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musicplayer.data.Song
import com.example.musicplayer.service.MusicService
import com.example.musicplayer.ui.MusicViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 主 LazyColumn 中列表行上方固定头部项的数量
 * （正在播放卡片、进度条+播放控制、吸顶标签页+搜索框、列表标题）。
 * 列表行从这个下标开始，滚动定位逻辑依赖该值；
 * 在列表内容上方增删 `item { ... }` / `stickyHeader { ... }` 块时需同步更新。
 * （设置面板不在列表内，是覆盖在界面上的底部弹窗，见 [SettingsSheet]。）
 */
private const val LIST_HEADER_ITEM_COUNT = 4

/**
 * 主 LazyColumn 中吸顶块（标签页 + 搜索框）的下标：正在播放卡片、播放控制两个 item 之后。
 * 「吸顶块位于列表顶部」的滚动位置以它表示，进入专辑 / 歌手详情时用来到位。
 */
private const val LIST_STICKY_HEADER_INDEX = 2

/** 主 LazyColumn 中媒体播放控制卡片（进度条 + 播放控制）的下标。 */
private const val LIST_MEDIA_CONTROL_INDEX = 1

/** 悬浮窗歌曲名称的最大宽度占屏幕宽度的比例。 */
private const val FLOATING_TITLE_MAX_WIDTH_FRACTION = 0.3f

/** 设置弹窗高度上限占屏幕高度的比例：上方留出的遮罩区域用于点击关闭弹窗。 */
private const val SETTINGS_SHEET_MAX_HEIGHT_FRACTION = 0.5f

/** 设置弹窗内按钮的高度占 Material 默认按钮高度（40dp）的比例。 */
private const val SETTINGS_BUTTON_HEIGHT_FRACTION = 0.8f

/** 设置弹窗遮罩淡入淡出、面板滑入滑出的动画时长（毫秒）。 */
private const val SETTINGS_SHEET_ANIM_DURATION_MS = 250

/** 列表滚动条宽度。 */
private val LIST_SCROLLBAR_WIDTH = 3.dp

/** 列表滚动条淡入时长（毫秒）。 */
private const val LIST_SCROLLBAR_FADE_IN_MS = 120

/** 列表滚动条淡出时长（毫秒）。 */
private const val LIST_SCROLLBAR_FADE_OUT_MS = 350

/** 滚动停止后滚动条保持显示、延迟淡出的时间（毫秒）。 */
private const val LIST_SCROLLBAR_FADE_DELAY_MS = 700L

/** 列表很长时滑块的最小高度占视口高度的比例，避免滑块细到看不见。 */
private const val LIST_SCROLLBAR_MIN_THUMB_FRACTION = 0.08f

/**
 * 四个主标签页的固定顺序（全部 → 收藏 → 专辑 → 歌手），
 * 列表左右滑动按此顺序前后切换。
 */
private val MAIN_TAB_ORDER = listOf("all", "favorite", "album", "artist")

/**
 * 平滑滚动使 [index] 对应的条目最终停在视口垂直居中的位置。
 * 取代旧的手动逐行偏移/高度跟踪：先把条目滚进可视区（完成组合与测量），
 * 再用测得的尺寸做居中修正。
 */
private suspend fun LazyListState.animateScrollToItemCentered(index: Int) {
    animateScrollToItem(index)
    val info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    val delta = info.offset - (viewport - info.size) / 2
    if (delta != 0) animateScrollBy(delta.toFloat())
}

/**
 * 请求主列表在下一次布局时把下标为 [index] 的列表行排在列表区的第一行
 * （紧贴吸顶块下方），不播放滚动动画。
 *
 * 若直接以该行作为视口起点，它会被吸顶块盖住，所以起点要上移一个吸顶块的高度。
 * 这里把起点偏移写成负的吸顶块高度：布局时起点偏移为负，会依次回补上方各行的高度，
 * 最终该行正好落在吸顶块下沿。吸顶块高度取自最近一次布局。
 */
private fun LazyListState.requestRowAtListTop(index: Int) {
    val stickyHeaderHeight = layoutInfo.visibleItemsInfo
        .firstOrNull { it.index == LIST_STICKY_HEADER_INDEX }
        ?.size
        ?: 0
    requestScrollToItem(index, -stickyHeaderHeight)
}

/**
 * 空列表占位：与主列表视口等高，居中显示提示文字。
 * 撑满一屏是为了保证吸顶块下方仍有足够的可滚动内容——
 * 从别的标签页滚到深处后切到空标签页时，滚动位置不会被钳回 0
 * （即不会跳回整个布局顶部露出头部卡片）。
 */
@Composable
private fun EmptyListPlaceholder(text: String, listHeightPx: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(with(LocalDensity.current) { listHeightPx.toDp() }),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * 列表右侧滚动条：滚动（拖动、惯性滑动、动画滚动）时淡入显示，
 * 停止滚动后延迟淡出，默认不在静止状态下常驻。
 *
 * 滑块长度按可见条目与总条目数估算，滑块位置按当前滚动偏移估算；
 * 列表内容不足一屏（无法滚动）时不绘制。
 * 布局信息直接在绘制阶段读取，滚动时只重绘滚动条，不触发整页重组。
 */
@Composable
private fun ListScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .collectLatest { scrolling ->
                if (scrolling) {
                    alpha.animateTo(1f, tween(LIST_SCROLLBAR_FADE_IN_MS))
                } else {
                    delay(LIST_SCROLLBAR_FADE_DELAY_MS)
                    alpha.animateTo(0f, tween(LIST_SCROLLBAR_FADE_OUT_MS))
                }
            }
    }

    val thumbColor = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier.graphicsLayer { this.alpha = alpha.value }
    ) {
        val layoutInfo = listState.layoutInfo
        val visibleItems = layoutInfo.visibleItemsInfo
        val totalItems = layoutInfo.totalItemsCount
        if (totalItems == 0 || visibleItems.isEmpty()) return@Canvas

        val viewportSize =
            (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).toFloat()
        if (viewportSize <= 0f) return@Canvas

        val averageItemSize = visibleItems.sumOf { it.size }.toFloat() / visibleItems.size
        val estimatedContentSize = averageItemSize * totalItems
        // 内容不足一屏：没有可滚动空间，不显示滚动条。
        if (estimatedContentSize <= viewportSize) return@Canvas

        val thumbHeight = size.height * (viewportSize / estimatedContentSize)
            .coerceIn(LIST_SCROLLBAR_MIN_THUMB_FRACTION, 1f)
        val maxScroll = estimatedContentSize - viewportSize
        val scrollOffset =
            listState.firstVisibleItemIndex * averageItemSize +
                    listState.firstVisibleItemScrollOffset - layoutInfo.viewportStartOffset
        val progress = (scrollOffset / maxScroll).coerceIn(0f, 1f)
        val thumbTop = (size.height - thumbHeight) * progress

        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(0f, thumbTop),
            size = Size(size.width, thumbHeight),
            cornerRadius = CornerRadius(size.width / 2f, size.width / 2f)
        )
    }
}

/**
 * 专辑 / 歌手详情歌曲列表的底部占位高度记录。
 *
 * @property key 所属详情的标识（见 [YMusicScreen] 中的 detailListKey）
 * @property heightPx 占位高度（px）
 */
private data class DetailListFill(val key: String, val heightPx: Int)

/**
 * 应用主界面：顶部标题栏 + 正在播放卡片 + 标签页 + 搜索框 +
 * 播放控制 + 歌曲列表，以及设置底部弹窗、悬浮按钮和加载遮罩。
 * 状态以参数注入（收集自 ViewModel 的 StateFlow），用户操作以 on* 回调上抛。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
    showFloatingPlayer: Boolean,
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
    onSetShowFloatingPlayer: (Boolean) -> Unit,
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

    // ---- 界面本地状态 ----
    var selectedTab by remember { mutableStateOf("all") }            // 当前标签页：all / favorite / album / artist / queue / playlist
    var selectedAlbum by remember { mutableStateOf<String?>(null) }  // 专辑页选中的专辑（null 表示还在专辑列表层）
    var selectedArtist by remember { mutableStateOf<String?>(null) } // 歌手页选中的歌手（null 表示还在歌手列表层）
    var playlistNameInput by remember { mutableStateOf("") }         // 新建歌单名称输入框文本
    var selectedPlaylistName by remember { mutableStateOf<String?>(null) } // 歌单页选中的歌单（null 表示还在歌单列表层）
    // 设置弹窗的显示状态：targetState 为目标（true = 显示）；
    // 进 / 退场动画播完之前 currentState 仍保持原值，可据此判断弹窗是否还在屏幕上。
    val settingsSheetVisible = remember { MutableTransitionState(false) }
    var showAboutDialog by remember { mutableStateOf(false) }        // 「关于」对话框是否显示
    var showClearFavoritesDialog by remember { mutableStateOf(false) } // 「清空收藏」确认框是否显示
    var excludedExpanded by remember { mutableStateOf(false) }       // 设置弹窗「已排除目录」是否展开
    var musicFoldersExpanded by remember { mutableStateOf(true) }    // 设置弹窗「音乐目录」是否展开
    var localVolume by remember { mutableStateOf(volume) }           // 音量滑块的本地即时值

    // 设置弹窗显示期间，系统返回键只关闭弹窗、不退出界面。
    // 退场动画播完之前弹窗仍在屏幕上，这段时间继续拦截返回键，
    // 避免连按返回时第二次按键直接退出应用。
    BackHandler(enabled = settingsSheetVisible.currentState || settingsSheetVisible.targetState) {
        settingsSheetVisible.targetState = false
    }

    val listState = rememberLazyListState()                           // 主列表的滚动状态
    var listHeightPx by remember { mutableStateOf(0) }                // 主列表视口高度（px），空列表占位用
    var listTopPx by remember { mutableStateOf(0) }                   // 主列表视口顶部位置（px），滚动条定位用
    val scope = rememberCoroutineScope()                              // 协程作用域，用于启动滚动动画
    var scrollToAlbum by remember { mutableStateOf<String?>(null) }  // 从专辑详情返回时需要排到列表第一行的专辑名
    var scrollToArtist by remember { mutableStateOf<String?>(null) } // 从歌手详情返回时需要排到列表第一行的歌手名
    // 专辑 / 歌手详情歌曲列表的底部占位：最近一次算出的高度及其所属的详情。
    var detailListFill by remember { mutableStateOf<DetailListFill?>(null) }

    // 点击搜索框以外区域时清除其焦点（隐藏光标、收起软键盘）。
    val focusManager = LocalFocusManager.current
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }         // 根容器坐标，用于换算点击位置
    var searchFieldCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }  // 搜索框坐标

    // 从专辑 / 歌手详情返回：把刚查看的专辑 / 歌手排到列表的第一行（紧贴吸顶块下方），
    // 没有滚动过程。本效果先于返回后这一帧的布局执行：
    // 在新列表首次布局之前请求定位，列表一出现就停在目标位置。
    LaunchedEffect(scrollToAlbum) {
        val albumName = scrollToAlbum ?: return@LaunchedEffect
        val index = LIST_HEADER_ITEM_COUNT + albums.indexOfFirst { it.name == albumName }
        if (index >= LIST_HEADER_ITEM_COUNT) listState.requestRowAtListTop(index)
        scrollToAlbum = null
    }

    LaunchedEffect(scrollToArtist) {
        val artistName = scrollToArtist ?: return@LaunchedEffect
        val index = LIST_HEADER_ITEM_COUNT + artists.indexOfFirst { it.name == artistName }
        if (index >= LIST_HEADER_ITEM_COUNT) listState.requestRowAtListTop(index)
        scrollToArtist = null
    }

    // 是否处于专辑 / 歌手详情的歌曲列表（点列表标题可返回上一级列表）。
    val isSongListDetail = !isSearching && (
            (selectedTab == "album" && selectedAlbum != null) ||
                    (selectedTab == "artist" && selectedArtist != null)
            )
    // 当前详情的标识；不在详情中时为 null。
    val detailListKey = when {
        !isSongListDetail -> null
        selectedTab == "album" -> "album:${selectedAlbum}"
        else -> "artist:${selectedArtist}"
    }
    // 详情底部占位的高度：取当前详情的记录值；
    // 刚进入、尚未算出时先占整个视口高度，保证首次布局时内容够一屏。
    val detailListFillPx = detailListFill
        ?.takeIf { it.key == detailListKey }
        ?.heightPx
        ?: listHeightPx

    // 进入专辑 / 歌手详情歌曲列表：歌曲通常比原列表少很多，若沿用原列表的滚动位置，
    // 内容不够填满视口时 LazyColumn 会把位置钳回顶部（吸顶的标签页跳回下方、
    // 重新露出正在播放卡片），观感上是整页跳动。
    // 这里在切换内容的首次布局之前处理：若吸顶块已钉在顶部（上方卡片已滚出屏幕），
    // 就请求首次布局停在「吸顶块位于顶部、列表标题紧贴其下」的位置。
    // 本效果先于这一帧的布局执行，读到的还是上一个列表的滚动位置。
    LaunchedEffect(detailListKey) {
        if (detailListKey != null &&
            listState.firstVisibleItemIndex >= LIST_STICKY_HEADER_INDEX
        ) {
            listState.requestScrollToItem(LIST_STICKY_HEADER_INDEX, 0)
        }
    }

    // 正在播放行的背景高亮色（主题色半透明，深色模式下更浓）。
    val playingHighlight =
        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f)

    // 切换到某个主标签页：同时清掉专辑/歌手详情层级与搜索词（与点击标签页一致）。
    // 用 rememberUpdatedState 包一层，保证常驻的手势检测协程始终调用到最新版本。
    val selectMainTab = { tab: String ->
        selectedTab = tab
        selectedAlbum = null
        selectedArtist = null
        onSearchChange("")
    }
    val latestSelectMainTab by rememberUpdatedState(selectMainTab)
    val latestTab by rememberUpdatedState(selectedTab)

    // 用 remember 缓存派生列表：频繁的重组（如进度每 500ms 更新一次）
    // 不会在滚动时每一帧都重跑这些 filter/map 分配。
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

    // 详情歌曲不满一屏时，在列表底部加占位补满一屏：
    // 吸顶块 + 列表标题 + 歌曲行 + 占位 = 列表视口高度（歌曲行本身够多时占位为 0）。
    // 这样列表最远只能滚到吸顶块钉在顶部的位置，不会再往下滚出空白。
    // 歌曲行的高度要到布局之后才能读到，所以等一帧再按实际内容收窄占位。
    LaunchedEffect(detailListKey, listToShow, listHeightPx, showAlbumArt, showPath) {
        val key = detailListKey ?: return@LaunchedEffect
        if (listToShow.isEmpty()) return@LaunchedEffect
        // 布局前记录吸顶块是否已在顶部：之后占位高度变化时需要保持该位置。
        val stickyHeaderAtTop = listState.firstVisibleItemIndex >= LIST_STICKY_HEADER_INDEX

        // 等一帧，让详情列表完成布局，才能读到各条目的实际高度。
        withFrameNanos { }
        val lastRowIndex = LIST_HEADER_ITEM_COUNT - 1 + listToShow.size
        val measured = listState.layoutInfo.visibleItemsInfo
            .filter { it.index in LIST_STICKY_HEADER_INDEX..lastRowIndex }
        // 吸顶块、列表标题和全部歌曲行都在屏上时才能算出总高度；
        // 有歌曲行落在屏幕下方，说明内容已经撑满视口，无需占位。
        val heightPx = if (measured.size == lastRowIndex - LIST_STICKY_HEADER_INDEX + 1) {
            (listHeightPx - measured.sumOf { it.size }).coerceAtLeast(0)
        } else {
            0
        }
        detailListFill = DetailListFill(key = key, heightPx = heightPx)
        if (heightPx > 0 && stickyHeaderAtTop) {
            listState.requestScrollToItem(LIST_STICKY_HEADER_INDEX, 0)
        }
    }

    // 当前列表标题（随标签页 / 搜索 / 选中项变化，按语言本地化）。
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootCoords = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    // 初始 pass 只观察按下、不消费事件，子控件照常处理点击。
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial
                    )
                    val root = rootCoords ?: return@awaitEachGesture
                    if (!root.isAttached) return@awaitEachGesture
                    val field = searchFieldCoords
                    if (field == null || !field.isAttached) {
                        // 搜索框已不在布局中（如列表项被回收）：任意按下直接清除焦点。
                        focusManager.clearFocus()
                        return@awaitEachGesture
                    }
                    // 把按下位置换算到根布局坐标，与搜索框区域比较。
                    val pos = down.position + root.positionInRoot()
                    val fieldPos = field.positionInRoot()
                    val fieldW = field.size.width.toFloat()
                    val fieldH = field.size.height.toFloat()
                    val insideField = pos.x >= fieldPos.x && pos.x <= fieldPos.x + fieldW &&
                            pos.y >= fieldPos.y && pos.y <= fieldPos.y + fieldH
                    if (!insideField) focusManager.clearFocus()
                }
            }
    ) {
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
//                    Image(
//                        painter = painterResource(R.drawable.icon_king_one),
//                        contentDescription = null,
//                        modifier = Modifier.size(28.dp),
//                    )
                    Image(
                        painter = painterResource(R.drawable.icon_king_one),
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFFF0000),
                                            Color(0xFFFFFF00)
                                        )
                                    ),
                                    blendMode = BlendMode.SrcIn
                                )
                            }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Y³Music",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFF0000),
                                    Color(0xFFFFFF00)
                                )
                            ),
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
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
                        // 白天用深色图标、黑夜用浅色图标（与当前模式相反）。
                        iconTint = if (isDark) Color.White else Color.Black,
                        containerColor = Color.Transparent
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    ActionIconButton(
                        drawableRes = R.drawable.icon_scan_new,
                        contentDescription = if (language == LanguageManager.LANG_ZH) "扫描" else "Scan",
                        onClick = onScanClick,
                        iconSize = 30.dp,
                        iconTint = if (isDark) Color.White else Color.Black,
                        containerColor = Color.Transparent
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    ActionIconButton(
                        drawableRes = R.drawable.icon_settings,
                        contentDescription = if (language == LanguageManager.LANG_ZH) "设置" else "Settings",
                        onClick = {
                            settingsSheetVisible.targetState = !settingsSheetVisible.targetState
                        },
                        iconSize = 24.dp,
                        iconTint = if (isDark) Color.White else Color.Black,
                        containerColor = Color.Transparent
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
                                text = "Y³Music by R_Y\r\n\r\n\r\nPower by Android & Github & AI coding",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
//                                style = TextStyle(
//                                    brush = Brush.linearGradient(
//                                        listOf(
//                                            Color(0xFFFF0000),
//                                            Color(0xFFFFFF00)
//                                        )
//                                    ),
//                                    fontStyle = FontStyle.Italic
//                                )
                            )
                        }
                    },
                    confirmButton = {
//                        Row(
//                            modifier = Modifier.fillMaxWidth(),
//                            horizontalArrangement = Arrangement.Center
//                        ) {
                        TextButton(onClick = { showAboutDialog = false }) {
                            Text(
                                if (language == LanguageManager.LANG_ZH) "确定" else "OK",
                            )
                        }
//                        }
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
                    .onSizeChanged { listHeightPx = it.height }
                    .onGloballyPositioned { listTopPx = it.positionInRoot().y.roundToInt() }
                    .pointerInput(Unit) {
                        // 左右滑动列表切换主标签页：累计水平位移超过阈值（缓慢长滑）
                        // 或松手速度够快（甩动）都算切换；垂直滚动不受影响。
                        val swipeThresholdPx = 80.dp.toPx()
                        val flingVelocityPx = 800.dp.toPx() // px/s
                        var totalDrag = 0f
                        val tracker = VelocityTracker()
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                tracker.resetTracking()
                            },
                            onDragEnd = {
                                val vx = tracker.calculateVelocity().x
                                val distance = abs(totalDrag)
                                if (distance >= swipeThresholdPx || abs(vx) >= flingVelocityPx) {
                                    // 手指左滑（位移/速度为负）切到右侧的下一个标签页，右滑反之。
                                    val forward = if (distance >= swipeThresholdPx) {
                                        totalDrag < 0
                                    } else {
                                        vx < 0
                                    }
                                    val index = MAIN_TAB_ORDER.indexOf(latestTab)
                                    val target = index + if (forward) 1 else -1
                                    if (index >= 0 && target in MAIN_TAB_ORDER.indices) {
                                        latestSelectMainTab(MAIN_TAB_ORDER[target])
                                    }
                                }
                            },
                            onDragCancel = { totalDrag = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                totalDrag += dragAmount
                                tracker.addPosition(change.uptimeMillis, change.position)
                            }
                        )
                    }
            ) {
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
                            // 当前播放歌曲的专辑封面。
                            currentSong?.let { song ->
                                SongAlbumArt(song = song, size = 48.dp, logoAsPlaceholder = true)
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentSong?.title
                                        ?: if (language == LanguageManager.LANG_ZH) "未播放" else "Not playing",
                                    color = if (isDark) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentSong?.artist
                                        ?: if (language == LanguageManager.LANG_ZH) "请选择一首歌" else "Select a song",
                                    color = if (isDark) Color(0xFFBDBDBD) else Color(0xFF555555),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (currentSong != null && showPlayingAnimation) {
                                // 点击动画本身在 GIF 与帧动画之间切换。
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            onSetPlayingAnimationMode(
                                                if (playingAnimationMode == "gif") "frame" else "gif"
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (playingAnimationMode == "gif") {
                                        PlayingGifAnimation(
                                            isPlaying = isPlaying,
                                            modifier = Modifier.size(42.dp)
                                        )
                                    } else {
                                        PlayingFrameAnimation(
                                            isPlaying = isPlaying,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 卡片底部显示当前歌曲的码率和文件类型。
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
                                    text = listOfNotNull(
                                        meta.sampleRateHz?.let { formatSampleRate(it) },
                                        meta.bitrateKbps?.let { "$it kbps" },
                                        meta.sizeBytes?.let { formatFileSize(it) },
                                        meta.format
                                    ).joinToString(" · "),
                                    fontSize = 12.sp,
                                    // 行高与字号保持一致；否则继承的 24sp 行高
                                    // 会在文字下方多出约 6dp 空白，使文字离卡片
                                    // 底部比封面离顶部更远。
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 0.dp, bottom = 0.dp)
                            .background(
                                color = if (isDark) Color(0xFF1F1F1F) else Color(0xFFF0F0F0),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        if (currentSong != null) {
                            ProgressSlider(
                                positionMs = currentPositionMs,
                                durationMs = durationMs,
                                onSeek = onSeek,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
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
                                    buttonSize = 36.dp,
                                    iconSize = 36.dp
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
                                    buttonSize = 42.dp,
                                    iconSize = 36.dp
                                )
                                ActionIconButton(
                                    drawableRes = R.drawable.icon_next_normal,
                                    pressedDrawableRes = R.drawable.icon_next_pressed,
                                    contentDescription = if (language == LanguageManager.LANG_ZH) "下一首" else "Next",
                                    onClick = onNextClick,
                                    buttonSize = 36.dp,
                                    iconSize = 36.dp
                                )
                            }
                            ActionIconButton(
                                drawableRes = when (playMode) {
                                    PlayMode.LIST_LOOP -> R.drawable.icon_mode_list_loop_pressed
                                    PlayMode.SHUFFLE -> R.drawable.icon_mode_shuffle_pressed
                                    PlayMode.SINGLE_LOOP -> R.drawable.icon_mode_single_loop_pressed
                                },
                                pressedDrawableRes = when (playMode) {
                                    PlayMode.LIST_LOOP -> R.drawable.icon_mode_list_loop_normal
                                    PlayMode.SHUFFLE -> R.drawable.icon_mode_shuffle_normal
                                    PlayMode.SINGLE_LOOP -> R.drawable.icon_mode_single_loop_normal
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
                }

                stickyHeader {
                    // 吸顶块：标签页 + 搜索框一起固定。上滑时上方卡片先滚出屏幕，
                    // 当标签页到达列表顶部后整块钉住不动，之后只有下方音乐列表继续滚动。
                    // 必须画不透明背景（与页面背景同色），否则列表行会从块下方露出。
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(0.dp, 0.dp, 0.dp, 4.dp)
                    ) {
                        // 固定一行显示四个标签页按钮并平分宽度，不随语言文字长短换行。
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TabButton(
                                text = if (language == LanguageManager.LANG_ZH) "全部" else "All",
                                selected = selectedTab == "all",
                                onClick = { selectMainTab("all") },
                                modifier = Modifier.weight(1f)
                            )
                            TabButton(
                                text = if (language == LanguageManager.LANG_ZH) "收藏" else "Favorites",
                                selected = selectedTab == "favorite",
                                onClick = { selectMainTab("favorite") },
                                modifier = Modifier.weight(1f)
                            )
                            TabButton(
                                text = if (language == LanguageManager.LANG_ZH) "专辑" else "Albums",
                                selected = selectedTab == "album",
                                onClick = { selectMainTab("album") },
                                modifier = Modifier.weight(1f)
                            )
                            TabButton(
                                text = if (language == LanguageManager.LANG_ZH) "歌手" else "Artists",
                                selected = selectedTab == "artist",
                                onClick = { selectMainTab("artist") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 搜索框：用 BasicTextField 自绘（固定 42dp 高、文字垂直居中）。
                        // M3 OutlinedTextField 自带上下各 16dp 内边距（24dp 文字 = 默认
                        // 56dp 高），强制压到 42dp 时文字下半部分会被裁掉且内边距无参可调，
                        // 故改为这里完全自绘；背景仍与正在播放卡片样式一致。
                        BasicTextField(
                            value = searchText,
                            onValueChange = { text ->
                                // 不接受换行符，最多 15 个字符。
                                val sanitized = text.filterNot { it == '\n' || it == '\r' }
                                onSearchChange(sanitized.take(15))
                            },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                // 默认约 56dp，压到 42dp（-25%）以缩小吸顶块占用的竖向空间。
                                .height(42.dp)
                                .background(
                                    color = if (isDark) Color(0xFF1F1F1F) else Color(0xFFF0F0F0),
                                    shape = RoundedCornerShape(21.dp)
                                )
                                .onGloballyPositioned { searchFieldCoords = it },
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchText.isEmpty()) {
                                        Text(
                                            if (language == LanguageManager.LANG_ZH) "搜索歌曲 / 歌手 / 专辑"
                                            else "Search song / artist / album",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSongListDetail) {
                                "← $listTitle (${listToShow.size})"
                            } else {
                                "$listTitle (${listToShow.size})"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = isSongListDetail) {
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
                                    // 歌单名按权重占满剩余宽度：名称过长时只在左侧换行，
                                    // 不会把右侧删除按钮挤没。
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(playlist.name, modifier = Modifier.weight(1f))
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
                        if (albums.isEmpty()) {
                            item(key = "empty-albums-placeholder") {
                                EmptyListPlaceholder(
                                    text = if (language == LanguageManager.LANG_ZH) "暂无专辑" else "No albums yet",
                                    listHeightPx = listHeightPx
                                )
                            }
                        } else {
                            items(albums, key = { it.name }) { album ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { selectedAlbum = album.name },
                                    // 左侧内容按权重占满剩余宽度，右侧歌曲数先按自身内容测量：
                                    // 专辑名过长时只在左侧内部换行，不会挤压右侧歌曲数。
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // 专辑封面与歌曲列表一致：受设置中的「专辑图片」开关控制，
                                    // 显示时以 48dp 圆角封面 + 10dp 间距排在标题左侧。
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (showAlbumArt) {
                                            SongAlbumArt(song = album.coverSong, size = 48.dp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                        }
                                        Column {
                                            Text(album.name, fontWeight = FontWeight.Bold)
                                            Text(album.artist)
                                        }
                                    }
                                    Text("${album.count} ${if (language == LanguageManager.LANG_ZH) "首" else "songs"}")
                                }
                            }
                        }
                    }

                    !isSearching && selectedTab == "artist" && selectedArtist == null -> {
                        if (artists.isEmpty()) {
                            item(key = "empty-artists-placeholder") {
                                EmptyListPlaceholder(
                                    text = if (language == LanguageManager.LANG_ZH) "暂无歌手" else "No artists yet",
                                    listHeightPx = listHeightPx
                                )
                            }
                        } else {
                            items(artists, key = { it.name }) { artist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { selectedArtist = artist.name },
                                    // 同专辑列表：歌手名过长时只在左侧换行，不会挤压右侧歌曲数。
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(artist.name, modifier = Modifier.weight(1f))
                                    Text("${artist.count} ${if (language == LanguageManager.LANG_ZH) "首" else "tracks"}")
                                }
                            }
                        }
                    }

                    !isSearching && selectedTab == "queue" -> {
                        if (queue.isEmpty()) {
                            item {
                                Text(if (language == LanguageManager.LANG_ZH) "暂无播放列表" else "Queue is empty")
                            }
                        } else {
                            // 队列中可能重复出现同一首歌，key 还带上位置下标以保证唯一。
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
                        if (listToShow.isEmpty()) {
                            item(key = "empty-list-placeholder") {
                                EmptyListPlaceholder(
                                    text = if (language == LanguageManager.LANG_ZH) "暂无歌曲" else "No songs yet",
                                    listHeightPx = listHeightPx
                                )
                            }
                        } else {
                            items(
                                listToShow,
                                key = { song ->
                                    // 伪「打开专辑/歌手」行的 id 为 -1；给它们不会与
                                    // 真实歌曲 id 冲突的稳定 key。
                                    if (song.id == -1L) "fake-${song.title}-${song.album}" else song.id
                                }
                            ) { song ->
                                if (song.id == -1L) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                            .clickable {
                                                if (selectedTab == "album") selectedAlbum =
                                                    song.album
                                                if (selectedTab == "artist") selectedArtist =
                                                    song.artist
                                            },
                                        // 同专辑列表：专辑 / 歌手名过长时只在左侧换行，不会挤压右侧「查看」。
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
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

                            // 专辑 / 歌手详情：歌曲不满一屏时，在列表底部加占位补满一屏。
                            if (isSongListDetail && detailListFillPx > 0) {
                                item(key = "detail-list-fill-placeholder") {
                                    Spacer(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(with(LocalDensity.current) {
                                                detailListFillPx.toDp()
                                            })
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 全部 / 收藏 / 专辑 / 歌手四个列表右侧显示滚动条；滚动时出现，停止后淡出。
        // 叠在根容器上，竖直位置对齐 LazyColumn 的可视区域（不随列表内容滚动）。
        val showListScrollbar =
            selectedTab == "all" || selectedTab == "favorite" ||
                    selectedTab == "album" || selectedTab == "artist"
        if (showListScrollbar) {
            val density = LocalDensity.current
            ListScrollbar(
                listState = listState,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp)
                    .offset { IntOffset(0, listTopPx) }
                    .height(with(density) { listHeightPx.toDp() })
                    .width(LIST_SCROLLBAR_WIDTH)
            )
        }

        // 悬浮按钮：歌曲类标签页（全部 / 收藏 / 播放列表）是「定位 + 回到顶部」两个按钮；
        // 专辑 / 歌手列表里没有正在播放的条目可定位，只保留「回到顶部」一个按钮，
        // 拖拽、吸附、透明度变化与前者一致。
        // 这些页面共用同一个调用点，切换时按钮簇停留在用户拖放后的位置。
        val showLocateButton =
            selectedTab == "all" || selectedTab == "favorite" || selectedTab == "queue"
        val showScrollTopButton = showLocateButton ||
                (selectedTab == "album" && selectedAlbum == null) ||
                (selectedTab == "artist" && selectedArtist == null)
        // 媒体播放控制卡片（进度条 + 播放控制）是否仍在列表视口内可见。
        val mediaControlCardVisible by remember {
            derivedStateOf {
                val info = listState.layoutInfo
                // 首次布局前没有可见项信息，先按卡片可见处理，避免启动时悬浮播放器闪现。
                if (info.visibleItemsInfo.isEmpty()) return@derivedStateOf true
                info.visibleItemsInfo.any { item ->
                    item.index == LIST_MEDIA_CONTROL_INDEX &&
                            item.offset + item.size > info.viewportStartOffset &&
                            item.offset < info.viewportEndOffset
                }
            }
        }
        // 控制卡片上滑出屏幕后，在悬浮按钮簇中显示歌曲名称与播放控制按钮
        // （可在设置中关闭）。
        val floatingPlayerVisible = showFloatingPlayer &&
                !mediaControlCardVisible && currentSong != null
        DraggableFloatingButtons(
            language = language,
            // 详情页没有定位 / 回到顶部按钮，但控制卡片滚出后仍需显示悬浮迷你播放器。
            visible = showScrollTopButton || floatingPlayerVisible,
            showLocate = showLocateButton,
            showScrollTop = showScrollTopButton,
            showFloatingPlayer = floatingPlayerVisible,
            songTitle = currentSong?.title.orEmpty(),
            isPlaying = isPlaying,
            onPrevious = onPreviousClick,
            onPlayPause = onPlayPauseClick,
            onNext = onNextClick,
            onLocate = {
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
            onScrollTop = {
                scope.launch { listState.animateScrollToItem(0) }
            }
        )

        // 设置弹窗：遮罩整层淡入淡出，面板自身再叠加从屏幕底部滑入 / 滑出的位移动画。
        AnimatedVisibility(
            visibleState = settingsSheetVisible,
            enter = fadeIn(tween(SETTINGS_SHEET_ANIM_DURATION_MS)),
            exit = fadeOut(tween(SETTINGS_SHEET_ANIM_DURATION_MS)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 遮罩：拦截传给下层界面的触摸；点击弹窗以外的区域时关闭弹窗。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            settingsSheetVisible.targetState = false
                        }
                )
                SettingsSheet(
                    language = language,
                    isDark = isDark,
                    autoPlay = autoPlay,
                    showAlbumArt = showAlbumArt,
                    showPath = showPath,
                    playingAnimationMode = playingAnimationMode,
                    showPlayingAnimation = showPlayingAnimation,
                    showFloatingPlayer = showFloatingPlayer,
                    musicFolders = musicFolders,
                    excludedFolders = excludedFolders,
                    musicFoldersExpanded = musicFoldersExpanded,
                    excludedExpanded = excludedExpanded,
                    onSetAutoPlay = onSetAutoPlay,
                    onSetShowAlbumArt = onSetShowAlbumArt,
                    onSetShowPath = onSetShowPath,
                    onSetPlayingAnimationMode = onSetPlayingAnimationMode,
                    onSetShowPlayingAnimation = onSetShowPlayingAnimation,
                    onSetShowFloatingPlayer = onSetShowFloatingPlayer,
                    onSetThemeColor = onSetThemeColor,
                    onLanguageChange = onLanguageChange,
                    onToggleMusicFolders = { musicFoldersExpanded = !musicFoldersExpanded },
                    onToggleExcludedFolders = { excludedExpanded = !excludedExpanded },
                    onAddExcludedFolder = onAddExcludedFolder,
                    onRemoveExcludedFolder = onRemoveExcludedFolder,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        // 在整层淡入淡出之外，面板再单独从底部滑入 / 滑出。
                        .animateEnterExit(
                            enter = slideInVertically(
                                tween(SETTINGS_SHEET_ANIM_DURATION_MS)
                            ) { it },
                            exit = slideOutVertically(
                                tween(SETTINGS_SHEET_ANIM_DURATION_MS)
                            ) { it }
                        ),
                    themeColor = themeColor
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

/**
 * 设置底部弹窗：从屏幕底部滑入的面板（遮罩与动画见 [YMusicScreen]）。
 * 内容（含目录列表）高度超过屏幕的 [SETTINGS_SHEET_MAX_HEIGHT_FRACTION] 时，
 * 超出部分在弹窗内部滚动。
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun SettingsSheet(
    language: String,
    isDark: Boolean,
    autoPlay: Boolean,
    showAlbumArt: Boolean,
    showPath: Boolean,
    playingAnimationMode: String,
    showPlayingAnimation: Boolean,
    showFloatingPlayer: Boolean,
    themeColor: Int,
    musicFolders: List<String>,
    excludedFolders: List<String>,
    musicFoldersExpanded: Boolean,
    excludedExpanded: Boolean,
    onSetAutoPlay: (Boolean) -> Unit,
    onSetShowAlbumArt: (Boolean) -> Unit,
    onSetShowPath: (Boolean) -> Unit,
    onSetPlayingAnimationMode: (String) -> Unit,
    onSetShowPlayingAnimation: (Boolean) -> Unit,
    onSetShowFloatingPlayer: (Boolean) -> Unit,
    onSetThemeColor: (Int) -> Unit,
    onLanguageChange: (String) -> Unit,
    onToggleMusicFolders: () -> Unit,
    onToggleExcludedFolders: () -> Unit,
    onAddExcludedFolder: (String) -> Unit,
    onRemoveExcludedFolder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // 「色盘」弹窗是否显示：确认后把在色盘上滑选的颜色应用为主题色。
        var showColorWheelDialog by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // 高度不超过屏幕的设定比例，保证弹窗上方始终留有可点击关闭的遮罩区域。
                .heightIn(max = maxHeight * SETTINGS_SHEET_MAX_HEIGHT_FRACTION)
                // 内容超出高度上限时在弹窗内部滚动。
                .verticalScroll(rememberScrollState())
                .background(
                    color = if (isDark) Color(0xFF1F1F1F) else Color(0xFFF0F0F0),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
                .padding(16.dp)
        ) {
//            Text(if (language == LanguageManager.LANG_ZH) "音量" else "Volume")
//            Slider(
//                value = localVolume,
//                onValueChange = {
//                    localVolume = it
//                    onSetVolume(it)
//                },
//                track = { ThinSliderTrack(it) },
//                thumb = { SliderImageThumb() }
//            )

            Text(if (language == LanguageManager.LANG_ZH) "自动播放" else "Auto play")
            SettingsButton(onClick = { onSetAutoPlay(!autoPlay) }) {
                Text(
                    if (autoPlay) {
                        if (language == LanguageManager.LANG_ZH) "关闭自动播放" else "Turn off autoplay"
                    } else {
                        if (language == LanguageManager.LANG_ZH) "开启自动播放" else "Turn on autoplay"
                    },
                    color = if (isDark) Color.White else Color.White,
                )
            }

            Text(if (language == LanguageManager.LANG_ZH) "专辑图片" else "Album art")
            SettingsButton(onClick = { onSetShowAlbumArt(!showAlbumArt) }) {
                Text(
                    if (showAlbumArt) {
                        if (language == LanguageManager.LANG_ZH) "隐藏专辑图片" else "Hide album art"
                    } else {
                        if (language == LanguageManager.LANG_ZH) "显示专辑图片" else "Show album art"
                    },
                    color = if (isDark) Color.White else Color.White,
                )
            }

            Text(if (language == LanguageManager.LANG_ZH) "歌曲路径" else "Song path")
            SettingsButton(onClick = { onSetShowPath(!showPath) }) {
                Text(
                    if (showPath) {
                        if (language == LanguageManager.LANG_ZH) "隐藏歌曲路径" else "Hide song path"
                    } else {
                        if (language == LanguageManager.LANG_ZH) "显示歌曲路径" else "Show song path"
                    },
                    color = if (isDark) Color.White else Color.White,
                )
            }

            Text(if (language == LanguageManager.LANG_ZH) "播放动画" else "Playing animation")
            SettingsButton(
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
                    },
                    color = if (isDark) Color.White else Color.White,
                )
            }

            Text(if (language == LanguageManager.LANG_ZH) "动画显示" else "Show animation")
            SettingsButton(onClick = { onSetShowPlayingAnimation(!showPlayingAnimation) }) {
                Text(
                    if (showPlayingAnimation) {
                        if (language == LanguageManager.LANG_ZH) "隐藏动画" else "Hide animation"
                    } else {
                        if (language == LanguageManager.LANG_ZH) "显示动画" else "Show animation"
                    },
                    color = if (isDark) Color.White else Color.White,
                )
            }

            Text(
                if (language == LanguageManager.LANG_ZH) {
                    "悬浮窗播放控制"
                } else {
                    "Floating player controls"
                }
            )
            SettingsButton(onClick = { onSetShowFloatingPlayer(!showFloatingPlayer) }) {
                Text(
                    if (showFloatingPlayer) {
                        if (language == LanguageManager.LANG_ZH) {
                            "隐藏悬浮窗歌曲及播放控制"
                        } else {
                            "Hide floating song & controls"
                        }
                    } else {
                        if (language == LanguageManager.LANG_ZH) {
                            "显示悬浮窗歌曲及播放控制"
                        } else {
                            "Show floating song & controls"
                        }
                    },
                    color = if (isDark) Color.White else Color.White,
                )
            }

            Text(if (language == LanguageManager.LANG_ZH) "主题色" else "Theme color")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    0xFFEF4444.toInt(),
                    0xFFF59E0B.toInt(),
                    0xFF10B981.toInt(),
                    0xFF06B6D4.toInt(),
                    0xFF4F46E5.toInt()
                ).forEach { color ->
                    Box(
                        modifier = Modifier
                            .background(Color(color), RoundedCornerShape(6.dp))
                            .padding(12.dp)
                            .clickable { onSetThemeColor(color) }
                    )
                }
                // 「色盘」按钮：样式与前面的主题色块一致（同尺寸的圆角小方块），
                // 用主题色渐变填充以区别于纯色块，点击打开色盘弹窗滑动自定义选色。
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFFFF0000),
                                    Color(0xFFFFFF00)
                                )
                            ),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(12.dp)
                        .clickable { showColorWheelDialog = true }
                )
            }

            // 色盘弹窗：「确定」应用滑选颜色，「取消」或点击弹窗外部仅关闭。
            if (showColorWheelDialog) {
                ColorWheelDialog(
                    language = language,
                    initialColor = themeColor,
                    onConfirm = { color ->
                        onSetThemeColor(color)
                        showColorWheelDialog = false
                    },
                    onDismiss = { showColorWheelDialog = false }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SettingsButton(onClick = { onLanguageChange(LanguageManager.LANG_ZH) }) {
                    Text(
                        "中文",
                        color = if (isDark) Color.White else Color.White,
                    )
                }
                SettingsButton(onClick = { onLanguageChange(LanguageManager.LANG_EN) }) {
                    Text(
                        "English",
                        color = if (isDark) Color.White else Color.White,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleMusicFolders() },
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
                                    onClick = { onAddExcludedFolder(folder) },
                                    buttonSize = 28.dp,
                                    iconSize = 20.dp,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExcludedFolders() },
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
                                    contentDescription = if (language == LanguageManager.LANG_ZH) "添加" else "Add",
                                    onClick = { onRemoveExcludedFolder(folder) },
                                    buttonSize = 28.dp,
                                    iconSize = 14.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 色盘弹窗：圆形 HSV 色盘，手指按下即在触摸点取色，滑动时指示圈实时跟随；
 * 点「确定」通过 [onConfirm] 应用所选颜色，点「取消」或弹窗外部仅关闭。
 *
 * 标题行中间有当前所选颜色的预览色块：与标题文字中线对齐、在弹窗内水平居中，
 * 宽高与设置页「主题色」里的色块一致；色块正下方实时显示所选颜色的十六进制色值
 * （#AARRGGBB，形如 #FF000000），拖动取色时同步刷新。
 *
 * 纵向留白按 24dp 节奏：弹窗自身给标题区 16dp 的 bottom 内边距，色盘上方再补
 * 8dp，与「色盘 → 按钮」之间默认的 24dp 对称。
 *
 * 色盘圆周方向铺开色相（0°~360°），圆心到边缘为饱和度（圆心白、边缘纯色），明度固定为 1；
 * 初始指示圈位置由当前主题色反推。
 */
@Composable
private fun ColorWheelDialog(
    language: String,
    initialColor: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    // 初始色相 / 饱和度由当前主题色换算而来。
    val initialHsv = FloatArray(3)
    android.graphics.Color.colorToHSV(initialColor, initialHsv)
    var hue by remember { mutableStateOf(initialHsv[0]) }
    var saturation by remember { mutableStateOf(initialHsv[1]) }
    val selectedColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, 1f)))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            // 标题行占满弹窗内容宽度，预览色块才能在弹窗内水平居中。
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (language == LanguageManager.LANG_ZH) "色盘" else "Color wheel",
                        fontSize = 18.sp
                    )
                    // 当前所选颜色的预览：与标题文字中线对齐（垂直居中），并在弹窗内水平居中；
                    // 构造与「主题色」里的色块相同（12dp 内边距撑起的 6dp 圆角小方块），宽高一致。
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(selectedColor, RoundedCornerShape(6.dp))
                            .padding(12.dp)
                    )
                }
                // 预览色块正下方显示十六进制色值（#AARRGGBB，形如 #FF000000），拖动取色时实时刷新；
                // 先转 Long 再掩去符号位，避免 Int 色值为负时按补码打出多余字符。
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format(
                        Locale.US, "#%08X",
                        selectedColor.toArgb().toLong() and 0xFFFFFFFFL
                    ),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    // 弹窗标题区自带 16dp 的 bottom 内边距，再补 8dp 让「色值 → 色盘」
                    // 与「色盘 → 按钮」的 24dp 留白上下对称。
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(240.dp)
                        .pointerInput(Unit) {
                            val wheelCenter = Offset(size.width / 2f, size.height / 2f)
                            val wheelRadius = size.width / 2f

                            // 在色盘上取色：由触摸点换算并更新色相 / 饱和度。
                            fun pickColorAt(position: Offset) {
                                colorWheelHueSaturationAt(position, wheelCenter, wheelRadius).let {
                                    hue = it.first
                                    saturation = it.second
                                }
                            }
                            // 用手写事件循环而不用 detectDragGestures：detectDragGestures 必须等
                            // 拖动越过触摸阈值才开始，这里按下即取色，滑动时指示圈实时跟随。
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                down.consume()
                                pickColorAt(down.position)
                                while (true) {
                                    val change = awaitPointerEvent().changes
                                        .firstOrNull { it.id == down.id } ?: break
                                    if (change.isConsumed) break
                                    change.consume()
                                    pickColorAt(change.position)
                                    if (!change.pressed) break
                                }
                            }
                        }
                ) {
                    val wheelRadius = size.minDimension / 2f
                    // 色环：沿圆周依次铺开红→黄→绿→青→蓝→洋红→红，首尾相接。
                    drawCircle(
                        brush = sweepGradient(
                            listOf(
                                Color(0xFFFF0000),
                                Color(0xFFFFFF00),
                                Color(0xFF00FF00),
                                Color(0xFF00FFFF),
                                Color(0xFF0000FF),
                                Color(0xFFFF00FF),
                                Color(0xFFFF0000)
                            )
                        ),
                        radius = wheelRadius
                    )
                    // 再叠加白色（圆心不透明 → 边缘透明）的径向渐变：
                    // 同一半径处为同一色相，饱和度随半径从 0 渐变到 1。
                    drawCircle(
                        brush = radialGradient(listOf(Color.White, Color.White.copy(alpha = 0f))),
                        radius = wheelRadius
                    )
                    // 选取指示圈：深色外圈 + 白环保证在任何底色上都清晰可辨。
                    val angleRad = Math.toRadians(hue.toDouble())
                    val thumbCenter = Offset(
                        center.x + (cos(angleRad) * saturation * wheelRadius).toFloat(),
                        center.y + (sin(angleRad) * saturation * wheelRadius).toFloat()
                    )
                    val thumbRadius = 10.dp.toPx()
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.45f),
                        radius = thumbRadius + 4.dp.toPx(),
                        center = thumbCenter
                    )
                    drawCircle(color = selectedColor, radius = thumbRadius, center = thumbCenter)
                    drawCircle(
                        color = Color.White,
                        radius = thumbRadius,
                        center = thumbCenter,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedColor.toArgb()) }) {
                Text(if (language == LanguageManager.LANG_ZH) "确定" else "OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == LanguageManager.LANG_ZH) "取消" else "Cancel")
            }
        }
    )
}

/**
 * 把色盘上的触摸点换算为（色相，饱和度）：
 * 触摸点相对圆心的角度 → 色相（0°~360°），离圆心的距离与半径之比 → 饱和度（0~1，超出按边界截断）。
 */
private fun colorWheelHueSaturationAt(
    position: Offset,
    center: Offset,
    radius: Float
): Pair<Float, Float> {
    val dx = position.x - center.x
    val dy = position.y - center.y
    val saturation = (sqrt(dx * dx + dy * dy) / radius).coerceIn(0f, 1f)
    val hue = (Math.toDegrees(atan2(dy, dx).toDouble()).toFloat() + 360f) % 360f
    return hue to saturation
}

/**
 * 设置弹窗内的按钮：高度为 Material 默认按钮高度（[ButtonDefaults.MinHeight]，40dp）的
 * [SETTINGS_BUTTON_HEIGHT_FRACTION]；文字上下内边距同步缩小，使文字仍垂直居中。
 *
 * 按钮的占位高度保持 40dp（即默认按钮的可见高度），所以它与上下内容的间距不变。
 * 文字放不下而换行时，按钮高度随内容增加。
 */
@Composable
private fun SettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    CompositionLocalProvider(
        // Material 按钮默认占位 48dp（最小触控区域），这里把占位改为 40dp 的默认按钮高度。
        LocalMinimumInteractiveComponentSize provides ButtonDefaults.MinHeight
    ) {
        Button(
            onClick = onClick,
            // 指定最小高度后，按钮自带的 40dp 默认最小高度不再生效，高度由内容决定（至少 32dp）。
            modifier = modifier.heightIn(
                min = ButtonDefaults.MinHeight * SETTINGS_BUTTON_HEIGHT_FRACTION
            ),
            // 默认上下内边距为 8dp，这里减为 6dp，即 (32dp - 20sp 行高) / 2。
            contentPadding = PaddingValues(start = 12.dp, top = 6.dp, end = 12.dp, bottom = 6.dp),
            content = content
        )
    }
}

/**
 * 单条歌曲行：封面（可选）+ 标题/歌手/路径 + 时长 + 加入歌单（可选）+ 收藏按钮。
 * 正在播放的行以 [playingHighlight] 高亮，标题显示主题色。
 */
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

/**
 * 歌曲专辑封面：通过 [AlbumArtLoader] 异步加载（带缓存）；
 * 无封面时显示 ♪ 符号，或（可选）以应用 logo 占位。
 *
 * @param size 封面边长
 * @param logoAsPlaceholder 无封面时是否用应用 logo 占位
 */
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
            // 无封面时用应用 logo 作为默认图片。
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
 * 松手后滑块继续显示 seek 目标位置的最长时间：等待 500ms 一次的
 * 位置轮询追上进度，超时后才回退到实际上报的播放位置。
 */
private const val SEEK_HOLD_MAX_MS = 1500L

/**
 * 播放进度滑块：滑杆 + 已播放 / 总时长标签。
 * 拖动过程中滑块和已播放标签跟随手指（本地比例），[onSeek] 只在
 * 松手时触发一次，而不是每个拖动帧都真正 seek。
 *
 * 松手后滑块继续显示 seek 目标，直到上报的 [positionMs] 偏离
 * seek 前的值（轮询已反映 seek 结果）或超过 [SEEK_HOLD_MAX_MS]，
 * 避免滑块闪回到过期的旧位置。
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
    // 松手后保持在屏幕上的 seek 目标，以及松手瞬间上报的进度，
    // 用于判断轮询是否已追上。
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

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatDuration(displayMs),
            fontSize = 12.sp,
            modifier = Modifier.widthIn(min = 36.dp)
        )
        CompositionLocalProvider(
            LocalMinimumInteractiveComponentSize provides 24.dp
        ) {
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
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                track = { ThinSliderTrack(it) },
                thumb = { SliderImageThumb() }
            )
        }
        Text(
            text = formatDuration(durationMs),
            fontSize = 12.sp,
            modifier = Modifier.widthIn(min = 36.dp)
        )
    }
}

/**
 * 悬浮按钮簇（定位 + 回到顶部）：两个按钮作为一个整体，
 * 长按后可在全屏范围内拖动，抬起手指后按簇中心处于屏幕
 * 左半 / 右半自动吸附到最近的左 / 右边缘，垂直位置保持
 * 松手时的高度。未拖动时默认停留在左下角（16dp 边距）。
 *
 * 外层 [BoxWithConstraints] 铺满父容器且不拦截触摸，
 * 只有按钮簇本身接收手势，下层列表点击 / 滚动不受影响。
 *
 * [showLocate] 为 false 时只有「回到顶部」一个按钮（专辑 / 歌手列表），
 * 拖拽、吸附、透明度变化与两个按钮时相同；「定位」按钮显示或隐藏时，
 * 「回到顶部」按钮保持在原处，变化的高度由上方增减。
 *
 * [visible] 为 false 时不显示任何内容，但拖放后的位置会保留，
 * 按钮再次出现时（如从专辑详情返回）仍停在原处。
 *
 * [showFloatingPlayer] 为 true 时在按钮簇顶部显示悬浮迷你播放器：
 * 当前歌曲名称（不显示封面，最宽占屏幕 30%，超出部分跑马灯滚动）
 * 以及上一首 / 播放暂停 / 下一首按钮。媒体播放控制卡片上滑到不可见时
 * 由调用方打开，卡片重新可见时关闭。
 *
 * @param language 界面语言，用于按钮的无障碍描述
 * @param visible 是否显示按钮
 * @param showLocate 是否显示「定位到正在播放」按钮
 * @param showScrollTop 是否显示「回到顶部」按钮
 * @param showFloatingPlayer 是否显示歌曲名称与播放控制按钮
 * @param songTitle 当前播放歌曲名称
 * @param isPlaying 当前是否正在播放
 * @param onPrevious 点击「上一首」按钮
 * @param onPlayPause 点击「播放 / 暂停」按钮
 * @param onNext 点击「下一首」按钮
 * @param onLocate 点击「定位到正在播放」按钮
 * @param onScrollTop 点击「回到顶部」按钮
 */
@OptIn(ExperimentalFoundationApi::class)
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun DraggableFloatingButtons(
    language: String,
    visible: Boolean,
    showLocate: Boolean,
    showScrollTop: Boolean,
    showFloatingPlayer: Boolean,
    songTitle: String,
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onLocate: () -> Unit,
    onScrollTop: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 位置等状态须在 [visible] 判断之前声明：按钮暂时不显示时状态才不会丢失。
    var clusterSize by remember { mutableStateOf(IntSize.Zero) }
    // 簇左上角位置；null = 尚未测量，先用默认右下角摆放。
    var pos by remember { mutableStateOf<Offset?>(null) }
    // 按钮背景是否完全不透明：默认 / 松手 3 秒后为 50% 透明，
    // 长按拖动期间不透明，方便看清拖动位置。
    var opaque by remember { mutableStateOf(false) }
    var fadeJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    if (!visible) return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val parentWidthPx = constraints.maxWidth.toFloat()
        val parentHeightPx = constraints.maxHeight.toFloat()
        val edgeMarginPx = with(density) { 16.dp.toPx() }
        // 默认停在右下角时距屏幕底部的距离（px）。
        val bottomMarginPx = 20f

        // 松手 3 秒后回到 50% 透明。
        fun scheduleFade() {
            fadeJob?.cancel()
            fadeJob = scope.launch {
                delay(3000L)
                opaque = false
            }
        }

        fun clampPos(p: Offset): Offset {
            val w = clusterSize.width.toFloat()
            val h = clusterSize.height.toFloat()
            return Offset(
                p.x.coerceIn(0f, (parentWidthPx - w).coerceAtLeast(0f)),
                p.y.coerceIn(0f, (parentHeightPx - h).coerceAtLeast(0f))
            )
        }

        // 松手后按簇中心在屏幕左半 / 右半吸附到对应边缘，垂直位置不变。
        fun snapToEdge() {
            val cur = pos ?: return
            val w = clusterSize.width.toFloat()
            val targetX = if (cur.x + w / 2f < parentWidthPx / 2f) 0f
            else (parentWidthPx - w).coerceAtLeast(0f)
            scope.launch {
                animate(cur.x, targetX, animationSpec = tween(durationMillis = 200)) { v, _ ->
                    pos = clampPos(Offset(v, cur.y))
                }
            }
        }

        val placed = pos != null
        // 簇吸附在右边缘时，内容（迷你播放器 / 定位按钮）右对齐，避免按钮离开屏幕右缘。
        val alignEnd = pos != null &&
                pos!!.x + clusterSize.width / 2f > parentWidthPx / 2f
        Column(
            horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
            modifier = Modifier
                // 未初始化时按默认右下角摆放，初始化后切换为手动定位。
                .align(if (placed) Alignment.TopStart else Alignment.BottomEnd)
                .padding(
                    if (placed) {
                        PaddingValues(0.dp)
                    } else {
                        PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = with(density) { bottomMarginPx.toDp() }
                        )
                    }
                )
                .onSizeChanged { size ->
                    val current = pos
                    val previousWidth = clusterSize.width
                    val previousHeight = clusterSize.height
                    clusterSize = size
                    pos = if (current == null) {
                        // 首次布局：默认摆在右下角，距底部 20px。
                        Offset(
                            (parentWidthPx - size.width - edgeMarginPx).coerceAtLeast(0f),
                            (parentHeightPx - size.height - bottomMarginPx).coerceAtLeast(0f)
                        )
                    } else {
                        // 高度变化（迷你播放器 / 「定位」按钮显示或隐藏）时，位置上下平移相同的高度，
                        // 最下方的「回到顶部」按钮停在原处；宽度变化时靠右吸附的簇保持右边缘不动。
                        val alignRight = previousWidth > 0 &&
                                current.x + previousWidth / 2f >= parentWidthPx / 2f
                        val dx = if (alignRight) (previousWidth - size.width).toFloat() else 0f
                        clampPos(
                            Offset(
                                current.x + dx,
                                current.y + previousHeight - size.height
                            )
                        )
                    }
                }
                .offset {
                    val p = pos
                    if (p == null) IntOffset.Zero
                    else IntOffset(p.x.roundToInt(), p.y.roundToInt())
                }
                .pointerInput(parentWidthPx, parentHeightPx) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            fadeJob?.cancel()
                            opaque = true
                        },
                        onDragEnd = {
                            snapToEdge()
                            scheduleFade()
                        },
                        onDragCancel = {
                            snapToEdge()
                            scheduleFade()
                        },
                        onDrag = { change, amount ->
                            val cur = pos ?: Offset.Zero
                            pos = clampPos(Offset(cur.x + amount.x, cur.y + amount.y))
                            change.consume()
                        }
                    )
                },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 默认 / 松手 3 秒后 50% 透明，拖动期间不透明。
            val fabContainerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = if (opaque) 1f else 0.5f
            )
            if (showFloatingPlayer) {
                // 悬浮迷你播放器：歌曲名称（最宽占屏幕 30%，超出时跑马灯滚动）+ 播放控制，不显示封面。
                val maxTitleWidth = with(density) {
                    (parentWidthPx * FLOATING_TITLE_MAX_WIDTH_FRACTION).toDp()
                }
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .background(fabContainerColor, RoundedCornerShape(18.dp))
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = songTitle,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier
                            .widthIn(max = maxTitleWidth)
                            .clipToBounds()
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                initialDelayMillis = 1000,
                                velocity = 40.dp
                            )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    MiniControlButton(
                        drawableRes = R.drawable.icon_pre_normal,
                        contentDescription = if (language == LanguageManager.LANG_ZH) {
                            "上一首"
                        } else {
                            "Previous"
                        },
                        onClick = onPrevious
                    )
                    MiniControlButton(
                        drawableRes = if (isPlaying) {
                            R.drawable.icon_pause_normal
                        } else {
                            R.drawable.icon_play_normal
                        },
                        contentDescription = if (language == LanguageManager.LANG_ZH) {
                            if (isPlaying) "暂停" else "播放"
                        } else {
                            if (isPlaying) "Pause" else "Play"
                        },
                        onClick = onPlayPause,
                        iconSize = 22.dp
                    )
                    MiniControlButton(
                        drawableRes = R.drawable.icon_next_normal,
                        contentDescription = if (language == LanguageManager.LANG_ZH) {
                            "下一首"
                        } else {
                            "Next"
                        },
                        onClick = onNext
                    )
                }
            }
            if (showLocate) {
                FloatingActionButton(
                    onClick = onLocate,
                    containerColor = fabContainerColor,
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
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            if (showScrollTop) {
                FloatingActionButton(
                    onClick = onScrollTop,
                    containerColor = fabContainerColor,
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
    }
}

/** 悬浮迷你播放器里的小图标按钮（透明圆形点击区，白色图标）。 */
@Composable
private fun MiniControlButton(
    drawableRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 32.dp,
    iconSize: Dp = 20.dp
) {
    Box(
        modifier = modifier
            .size(buttonSize)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(drawableRes),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(iconSize)
        )
    }
}

/** 高度减半（2dp）的细进度条轨道：未填充段 + 主题色已填充段。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThinSliderTrack(sliderState: SliderState) {
    val fraction = sliderState.value.coerceIn(0f, 1f)
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = inactiveColor,
            size = size,
            cornerRadius = corner
        )
        if (fraction > 0f) {
            drawRoundRect(
                color = activeColor,
                size = Size(size.width * fraction, size.height),
                cornerRadius = corner
            )
        }
    }
}

/** 滑块的自定义图片滑钮（以主题色着色的窄图标）。 */
@Composable
private fun SliderImageThumb(
    thumbSize: Dp = 28.dp
) {
    Image(
        painter = painterResource(R.drawable.icon_thumb),
        contentDescription = null,
        modifier = Modifier
            .width(8.dp)
            .height(10.dp),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
    )
}

/**
 * 通用图标按钮：按住时切换为 [pressedDrawableRes]（若提供），
 * 点击前先清除输入焦点（收起软键盘）。
 */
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
        },
        // 完全透明背景时按压阴影也归零，避免按下时出现底色/投影。
        elevation = if (containerColor == Color.Transparent) {
            ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        } else {
            null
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

/**
 * 正在播放动画（帧动画版）：用 AndroidView 包装 ImageView 播放
 * frame_anim_playing 帧动画，并以主题色染色。
 */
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

/**
 * 正在播放动画（GIF 版）：API 28+ 用 ImageDecoder 解码 assets 中的
 * icon_anim_playing.gif 并播放；低版本回退到 [PlayingFrameAnimation]。
 */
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

/**
 * 顶部标签页按钮：选中时以主题色填充；点击前先清除输入焦点。
 *
 * [modifier] 传入 `Modifier.weight(1f)` 可让按钮平分一行宽度。
 * 按钮文字单行不换行：放不下时先收紧水平内边距（最小 4dp），
 * 再逐步缩小字号（最小 9sp），以显示全部文字。内边距与字号两个状态
 * 都以文字内容为 remember 的 key：切换语言（文字变化）后自动还原为默认值。
 */
@Composable
private fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val defaultFontSize = MaterialTheme.typography.labelLarge.fontSize
    val defaultPadding = ButtonDefaults.ContentPadding
    var fontSize by remember(text) { mutableStateOf(defaultFontSize) }
    var horizontalPadding by remember(text) {
        mutableStateOf(defaultPadding.calculateStartPadding(LayoutDirection.Ltr))
    }
    TextButton(
        onClick = {
            focusManager.clearFocus()
            onClick()
        },
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            top = defaultPadding.calculateTopPadding(),
            end = horizontalPadding,
            bottom = defaultPadding.calculateBottomPadding()
        ),
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { layout ->
                // 仍有溢出时：优先收紧水平内边距，收到最小值后再缩小字号。
                if (layout.hasVisualOverflow) {
                    when {
                        horizontalPadding > 4.dp -> horizontalPadding -= 4.dp
                        fontSize > 9.sp -> fontSize = (fontSize.value - 0.5f).sp
                    }
                }
            }
        )
    }
}

/** 把毫秒时长格式化为 "mm:ss" 形式的字符串。 */
private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format("%02d:%02d", minutes, seconds)
}

/** 把字节大小格式化为易读形式（如 "8.4 MB"）；不足 1MB 时以 KB 显示。 */
private fun formatFileSize(bytes: Long): String {
    return if (bytes >= 1024L * 1024L) {
        String.format("%.1f MB", bytes / (1024f * 1024f))
    } else {
        String.format("%d KB", bytes / 1024L)
    }
}

/** 把采样率（Hz）格式化为易读形式（如 "44.1 kHz"、"48 kHz"）。 */
private fun formatSampleRate(hz: Int): String {
    val khz = hz / 1000f
    return if (khz % 1f == 0f) {
        "${khz.toInt()} kHz"
    } else {
        String.format(Locale.ROOT, "%.1f kHz", khz)
    }
}

/**
 * 应用入口 Activity：申请存储权限、绑定播放服务、收集 ViewModel 状态
 * 并渲染 Compose 主界面 [YMusicScreen]，同时轮询服务同步播放状态。
 */
class MainActivity : ComponentActivity() {

    /** 主界面 ViewModel。 */
    private val viewModel: MusicViewModel by viewModels()

    /** 已绑定的播放服务实例；未绑定时为 null。 */
    private var musicService: MusicService? = null

    /** 是否已绑定服务。 */
    private var isBound = false

    /** 服务尚未连接时暂存的待执行操作，连接成功后执行。 */
    private var pendingServiceAction: ((MusicService) -> Unit)? = null

    /** 按系统版本选择需要的音频读取权限（Android 13+ 用细分的媒体权限）。 */
    private val requiredAudioPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    /** 权限申请启动器：授权后初始化扫描；拒绝则结束加载遮罩。 */
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                viewModel.initialize()
            } else {
                // 没有权限就永远扫不到歌；结束加载遮罩，别让它一直挂着。
                viewModel.markLoadingFinished()
            }
        }

    /** 服务连接回调：连接成功后同步播放模式并执行暂存的操作。 */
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

    /** 应用语言、初始化数据（含权限申请）、订阅状态并渲染界面。 */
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
            val showFloatingPlayer by viewModel.showFloatingPlayer.collectAsStateWithLifecycle()
            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
            val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
            val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()

            // 等歌曲列表真正加载并渲染完成（而不只是数据到达）再隐藏加载遮罩。
            var loadingVisible by remember { mutableStateOf(true) }
            LaunchedEffect(isLoading) {
                if (!isLoading) {
                    withFrameNanos { }
                    loadingVisible = false
                }
            }

            // 把恢复出的队列和当前歌曲推给播放服务但不开始播放，
            // 用户点播放键即可从保存的进度续播。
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
                        showFloatingPlayer = showFloatingPlayer,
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
                        onSetShowFloatingPlayer = { viewModel.setShowFloatingPlayer(it) },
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

            // 每 500ms 轮询一次服务：把播放进度、当前歌曲和播放状态同步到 ViewModel。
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

    /** 界面可见时绑定（并按需启动）播放服务。 */
    override fun onStart() {
        super.onStart()
        bindMusicService()
    }

    /** 界面不可见时解绑服务（服务本身继续在前台播放）。 */
    override fun onStop() {
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
        musicService = null
        super.onStop()
    }

    /** 以前台服务方式启动并绑定播放服务（已绑定时直接返回）。 */
    private fun bindMusicService() {
        if (isBound) return
        val intent = Intent(this, MusicService::class.java)
        ContextCompat.startForegroundService(this, intent)
        isBound = bindService(intent, serviceConnection, BIND_AUTO_CREATE)
    }

    /** 检查是否已持有音频读取权限。 */
    private fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            requiredAudioPermission
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * 服务已连接时立即执行 [action]；否则先触发绑定，
     * 连接成功后通过 [pendingServiceAction] 再执行。
     */
    private fun withService(action: (MusicService) -> Unit) {
        val service = musicService
        if (service != null) {
            action(service)
        } else {
            pendingServiceAction = action
            bindMusicService()
        }
    }

    /**
     * 播放 [list] 中的 [song]：把该列表设为播放队列并从这首歌开始播放，
     * 同时更新 UI 状态并记录最近播放。
     */
    private fun playSong(song: Song, list: List<Song>) {
        if (song.id < 0L) return
        val index = list.indexOfFirst { it.id == song.id }
        if (index < 0) return

        // 这首歌已在播放时直接忽略，而不是从头重播
        // （无论它是在哪个列表里被点击的）。
        if (viewModel.isPlaying.value && viewModel.currentSong.value?.id == song.id) return

        viewModel.setQueue(list)
        viewModel.setCurrentSong(song)
        viewModel.markRecentPlay(song)
        withService { it.setQueue(list, index) }
    }
}
