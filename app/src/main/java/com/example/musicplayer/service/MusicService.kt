package com.example.musicplayer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Binder
import android.os.IBinder
import android.os.SystemClock
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.musicplayer.LocalStateManager
import com.example.musicplayer.MainActivity
import com.example.musicplayer.PlayMode
import com.example.musicplayer.R
import com.example.musicplayer.SettingsManager
import com.example.musicplayer.data.Song
import kotlin.random.Random

/**
 * 前台播放服务：基于 ExoPlayer 播放音乐，并维护播放队列、播放模式、
 * 音频焦点、蓝牙断连自动暂停、MediaSession（系统媒体控制）和常驻通知。
 *
 * 通过 [LocalBinder] 与 Activity 绑定交互，不使用跨进程 IPC。
 */
class MusicService : Service() {

    /** 本地 Binder，供 Activity 绑定后拿到服务实例。 */
    private val binder = LocalBinder()

    /** ExoPlayer 播放器实例。 */
    private lateinit var player: ExoPlayer

    /** 系统媒体会话，向锁屏、通知、蓝牙等发布元数据与播放状态。 */
    private var mediaSession: MediaSessionCompat? = null

    /** 播放状态持久化管理器。 */
    private lateinit var localStateManager: LocalStateManager

    /** 应用设置管理器。 */
    private lateinit var settingsManager: SettingsManager

    /** 当前播放队列（内存中，按播放顺序排列）。 */
    private val queue = mutableListOf<Song>()

    /** 当前播放歌曲在 [queue] 中的下标；未播放时为 -1。 */
    private var currentIndex = -1

    /** 当前播放模式。 */
    private var currentMode = PlayMode.LIST_LOOP

    /** 系统音频管理器（焦点请求与设备监听）。 */
    private lateinit var audioManager: AudioManager

    /** 当前的音频焦点请求；为 null 表示当前未持有焦点。 */
    private var audioFocusRequest: AudioFocusRequest? = null

    /**
     * 蓝牙音频设备移除时自动暂停播放（如耳机 / 音箱断开连接）。
     * 使用 [AudioManager.registerAudioDeviceCallback]，因此无需蓝牙权限。
     */
    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
            val bluetoothRemoved = removedDevices.any {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                        it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
            }
            if (bluetoothRemoved) {
                pausePlayback()
            }
        }
    }

    /** 本地 Binder：把服务实例暴露给绑定的 Activity。 */
    inner class LocalBinder : Binder() {
        /** 返回 [MusicService] 实例。 */
        fun getService(): MusicService = this@MusicService
    }

    /**
     * 初始化播放器、音频焦点、媒体会话并进入前台。
     */
    override fun onCreate() {
        super.onCreate()
        localStateManager = LocalStateManager(this)
        settingsManager = SettingsManager(this)
        currentMode = localStateManager.getPlayMode()

        createNotificationChannel()

        player = ExoPlayer.Builder(this).build()
        player.volume = settingsManager.getVolume()

        audioManager = getSystemService(AudioManager::class.java)
        requestAudioFocus()
        audioManager.registerAudioDeviceCallback(audioDeviceCallback, null)

        // MediaSessionCompat 把元数据和播放状态发布给系统
        // （锁屏、通知栏、蓝牙、Android Auto 等）。
        mediaSession = MediaSessionCompat(this, "YMusic").apply {
            setSessionActivity(createSessionActivityPendingIntent())
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    requestAudioFocus()
                    player.play()
                    updatePlaybackState()
                }

                override fun onPause() {
                    player.pause()
                    updatePlaybackState()
                }

                override fun onSkipToNext() {
                    playNext()
                }

                override fun onSkipToPrevious() {
                    playPrevious()
                }

                override fun onSeekTo(pos: Long) {
                    seekTo(pos)
                }

                override fun onStop() {
                    player.pause()
                    updatePlaybackState()
                }
            })
            isActive = true
        }

        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    if (settingsManager.getAutoPlay()) {
                        playNext()
                    }
                }
                updatePlaybackState()
                updateNotification()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updatePlaybackState()
                updateNotification()
            }
        })

        startForeground(1, createNotification())
    }

    /** 绑定入口：返回本地 Binder。 */
    override fun onBind(intent: Intent?): IBinder = binder

    /**
     * 处理通知栏按钮发出的控制指令
     * （ACTION_PREVIOUS / ACTION_PLAY_PAUSE / ACTION_NEXT）。
     */
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "ACTION_PREVIOUS" -> playPrevious()
            "ACTION_PLAY_PAUSE" -> togglePlayPause()
            "ACTION_NEXT" -> playNext()
        }
        return START_STICKY
    }

    /**
     * 服务销毁前把当前播放状态（歌曲、进度、队列）持久化，
     * 并释放媒体会话、音频焦点、设备回调和播放器。
     */
    override fun onDestroy() {
        val song = getCurrentSong()
        if (song != null) {
            localStateManager.saveLastSongId(song.id)
            localStateManager.saveLastPosition(player.currentPosition)
        }
        localStateManager.saveQueue(queue.map { it.id })
        mediaSession?.release()
        abandonAudioFocus()
        audioManager.unregisterAudioDeviceCallback(audioDeviceCallback)
        player.release()
        super.onDestroy()
    }

    /**
     * 为音乐播放请求音频焦点。其他应用获得媒体焦点时——无论是
     * 永久丢失（AUDIOFOCUS_LOSS）还是短暂丢失
     * （AUDIOFOCUS_LOSS_TRANSIENT）——都暂停播放；
     * 不会自动恢复，由用户手动继续。
     */
    private fun requestAudioFocus() {
        if (audioFocusRequest != null) return

        val listener = AudioManager.OnAudioFocusChangeListener { changeType ->
            when (changeType) {
                AudioManager.AUDIOFOCUS_LOSS -> {
                    player.pause()
                    updatePlaybackState()
                    updateNotification()
                    // 永久丢失：释放请求，使下次手动恢复播放时会重新申请焦点。
                    // 否则应用在不持有焦点的情况下继续播放，后续的打断通知也不会送达。
                    abandonAudioFocus()
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    player.pause()
                    updatePlaybackState()
                    updateNotification()
                }
            }
        }

        audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setOnAudioFocusChangeListener(listener)
            .build()

        audioManager.requestAudioFocus(audioFocusRequest!!)
    }

    /** 释放音频焦点请求（如永久丢失或服务销毁时）。 */
    private fun abandonAudioFocus() {
        audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        audioFocusRequest = null
    }

    /** 设置播放模式并持久化。 */
    fun setPlayMode(mode: PlayMode) {
        currentMode = mode
        localStateManager.savePlayMode(mode)
    }

    /** 返回当前播放模式。 */
    fun getPlayMode(): PlayMode = currentMode

    /**
     * 替换整个播放队列，并从 [startIndex] 开始立即播放。
     * 传入空列表时停止播放并清空持久化的队列。
     */
    fun setQueue(songs: List<Song>, startIndex: Int = 0) {
        queue.clear()
        queue.addAll(songs)

        if (queue.isNotEmpty()) {
            currentIndex = startIndex.coerceIn(0, queue.lastIndex)
            playAt(currentIndex)
        } else {
            currentIndex = -1
            localStateManager.saveQueue(emptyList())
            player.stop()
        }
    }

    /** 返回当前队列的副本。 */
    fun getQueue(): List<Song> = queue.toList()

    /**
     * 按启动时恢复的场景加载保存的队列和当前歌曲，但不开始播放，
     * 用户点播放键即可从保存的进度继续。
     */
    fun restoreQueuePaused(songs: List<Song>, songId: Long, positionMs: Long = 0L) {
        if (songs.isEmpty()) return
        queue.clear()
        queue.addAll(songs)
        val index = songs.indexOfFirst { it.id == songId }
        currentIndex = if (index >= 0) index else 0
        val song = queue[currentIndex]
        val item = MediaItem.Builder()
            .setMediaId(song.id.toString())
            .setUri(song.uri)
            .build()
        player.setMediaItem(item)
        player.prepare()
        if (positionMs > 0L) player.seekTo(positionMs)
        mediaSession?.setMetadata(buildMediaMetadata(song))
        updatePlaybackState()
        updateNotification()
    }

    /**
     * 从保存的状态恢复播放：定位 [songId] 并从头（或 [positionMs]）开始播放；
     * 队列中找不到该歌曲时从第一首开始播放整个队列。
     */
    fun restoreFromSavedState(songId: Long, songs: List<Song>, positionMs: Long = 0L) {
        if (songs.isEmpty()) return

        val targetIndex = songs.indexOfFirst { it.id == songId }
        if (targetIndex == -1) {
            setQueue(songs, 0)
            if (positionMs > 0L) seekTo(positionMs)
            return
        }

        setQueue(songs, targetIndex)
        if (positionMs > 0L) {
            seekTo(positionMs)
        }
    }

    /**
     * 播放队列中下标为 [index] 的歌曲，并持久化当前歌曲和队列。
     *
     * @param autoSeekMs 起始进度（毫秒），大于 0 时跳到该进度播放
     */
    fun playAt(index: Int, autoSeekMs: Long = 0L) {
        if (queue.isNotEmpty() && index in queue.indices) {
            currentIndex = index
            val song = queue[index]
            localStateManager.saveLastSongId(song.id)
            localStateManager.saveQueue(queue.map { it.id })
            val item = MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(song.uri)
                .build()
            player.setMediaItem(item)
            player.prepare()
            if (autoSeekMs > 0L) player.seekTo(autoSeekMs)
            requestAudioFocus()
            player.play()
            mediaSession?.setMetadata(buildMediaMetadata(song))
            updatePlaybackState()
            updateNotification()
        }
    }

    /**
     * 按当前播放模式播放下一首：
     * 列表循环顺序前进、随机模式随机选取（避免重复当前曲）、
     * 单曲循环重播当前曲。
     */
    fun playNext() {
        if (queue.isEmpty()) return

        val nextIndex = when (currentMode) {
            PlayMode.LIST_LOOP -> {
                if (currentIndex >= 0) (currentIndex + 1) % queue.size else 0
            }
            PlayMode.SHUFFLE -> {
                if (queue.size > 1) {
                    var randomIndex = Random.nextInt(queue.size)
                    while (randomIndex == currentIndex && queue.size > 1) {
                        randomIndex = Random.nextInt(queue.size)
                    }
                    randomIndex
                } else {
                    0
                }
            }
            PlayMode.SINGLE_LOOP -> {
                currentIndex.takeIf { it >= 0 } ?: 0
            }
        }

        playAt(nextIndex)
    }

    /**
     * 按当前播放模式播放上一首：
     * 列表循环顺序后退（到头则到末尾）、随机模式随机选取（避免重复当前曲）、
     * 单曲循环重播当前曲。
     */
    fun playPrevious() {
        if (queue.isEmpty()) return

        val prevIndex = when (currentMode) {
            PlayMode.LIST_LOOP -> {
                if (currentIndex > 0) currentIndex - 1 else queue.lastIndex
            }
            PlayMode.SHUFFLE -> {
                if (queue.size > 1) {
                    var randomIndex = Random.nextInt(queue.size)
                    while (randomIndex == currentIndex && queue.size > 1) {
                        randomIndex = Random.nextInt(queue.size)
                    }
                    randomIndex
                } else {
                    0
                }
            }
            PlayMode.SINGLE_LOOP -> {
                currentIndex.takeIf { it >= 0 } ?: 0
            }
        }

        playAt(prevIndex)
    }

    /** 切换播放 / 暂停状态，并同步系统媒体会话和通知。 */
    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            requestAudioFocus()
            player.play()
        }
        updatePlaybackState()
        updateNotification()
    }

    /** 返回是否正在播放。 */
    fun isPlaying(): Boolean = player.isPlaying

    /** 暂停播放（仅在正在播放时生效），并同步媒体会话和通知。 */
    private fun pausePlayback() {
        if (player.isPlaying) {
            player.pause()
            updatePlaybackState()
            updateNotification()
        }
    }

    /** 返回当前播放的歌曲；队列为空或下标无效时返回 null。 */
    fun getCurrentSong(): Song? = if (currentIndex in queue.indices) queue[currentIndex] else null

    /** 返回当前播放进度（毫秒）。 */
    fun getCurrentPositionMs(): Long = player.currentPosition

    /** 返回当前歌曲总时长（毫秒）。 */
    fun getDurationMs(): Long = player.duration

    /** 跳转到指定进度（毫秒），负值忽略。 */
    fun seekTo(positionMs: Long) {
        if (positionMs >= 0L) {
            player.seekTo(positionMs)
            updatePlaybackState()
        }
    }

    /**
     * 设置播放音量（0f ~ 1f，越界自动收敛），
     * 同时保存到设置中供下次启动恢复。
     */
    fun setVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        player.volume = clamped
        settingsManager.saveVolume(clamped)
    }

    /** 返回当前播放音量。 */
    fun getVolume(): Float = player.volume

    /**
     * 构建发布给系统的媒体元数据（标题、歌手、专辑、时长、封面）。
     * 锁屏、通知栏、蓝牙设备和 Android Auto 都从这里读取。
     */
    private fun buildMediaMetadata(song: Song): MediaMetadataCompat {
        val builder = MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, song.title)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song.artist)
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, song.album)
            .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE, song.title)
            .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE, song.artist)
            .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, song.duration)

        loadArtworkBitmap(song)?.let { artwork ->
            builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, artwork)
            builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ART, artwork)
        } ?: run {
            // 无专辑封面时同步应用 Logo，保证锁屏 / 通知栏有封面可显示。
            logoArtworkBitmap()?.let { logo ->
                builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, logo)
                builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ART, logo)
            }
        }

        return builder.build()
    }

    /** 应用 Logo 位图缓存：无封面歌曲的 MediaSession 封面回退图。 */
    private var logoBitmap: Bitmap? = null

    /** 读取应用 Logo（logo_new_11）位图，解码一次后复用。 */
    private fun logoArtworkBitmap(): Bitmap? {
        if (logoBitmap == null) {
            logoBitmap = BitmapFactory.decodeResource(resources, R.drawable.logo_new_11)
        }
        return logoBitmap
    }

    /**
     * 加载歌曲封面位图：优先从 [Song.albumArtUri] 读取，
     * 失败或为空时回退读取音频文件内嵌的封面图。
     */
    private fun loadArtworkBitmap(song: Song): Bitmap? {
        val artworkUri = song.albumArtUri
        if (!artworkUri.isNullOrBlank()) {
            val decoded = try {
                contentResolver.openInputStream(Uri.parse(artworkUri))?.use { input ->
                    BitmapFactory.decodeStream(input)
                }
            } catch (_: Exception) {
                null
            }
            if (decoded != null) return decoded
        }

        val embedded = loadEmbeddedArtwork(song.uri) ?: return null
        return BitmapFactory.decodeByteArray(embedded, 0, embedded.size)
    }

    /** 读取音频文件内嵌的封面图字节；无法读取时返回 null。 */
    private fun loadEmbeddedArtwork(uriString: String): ByteArray? {
        if (uriString.isBlank()) return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(this, Uri.parse(uriString))
            retriever.embeddedPicture
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * 把播放状态（播放/暂停/缓冲、进度、倍速）发布到系统，
     * 使系统媒体控制能显示进度条和正确的播放/暂停按钮。
     */
    private fun updatePlaybackState() {
        val session = mediaSession ?: return

        val state = when {
            player.playbackState == Player.STATE_BUFFERING -> PlaybackStateCompat.STATE_BUFFERING
            player.isPlaying -> PlaybackStateCompat.STATE_PLAYING
            player.playbackState == Player.STATE_ENDED -> PlaybackStateCompat.STATE_STOPPED
            else -> PlaybackStateCompat.STATE_PAUSED
        }
        val actions = PlaybackStateCompat.ACTION_PLAY or
            PlaybackStateCompat.ACTION_PAUSE or
            PlaybackStateCompat.ACTION_PLAY_PAUSE or
            PlaybackStateCompat.ACTION_SEEK_TO or
            PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
        val playbackState = PlaybackStateCompat.Builder()
            .setActions(actions)
            .setState(
                state,
                player.currentPosition.coerceAtLeast(0L),
                if (player.isPlaying) 1f else 0f,
                SystemClock.elapsedRealtime()
            )
            .build()
        session.setPlaybackState(playbackState)
    }

    /** 构建点击通知跳回主界面的 PendingIntent（SingleTop 方式）。 */
    private fun createSessionActivityPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    /** 播放状态变化后刷新常驻通知。 */
    private fun updateNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(1, createNotification())
    }

    /** 创建播放通知渠道（Android 8.0+ 需要）。 */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "music_channel",
                "Music Playback",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * 构建常驻播放通知：显示当前歌曲信息、上一首/播放暂停/下一首按钮，
     * 并通过 MediaStyle 挂接媒体会话（进度条跟随播放状态）。
     */
    private fun createNotification(): Notification {
        val song = getCurrentSong()

        val openIntent = packageManager.getLaunchIntentForPackage(packageName)?.let {
            PendingIntent.getActivity(
                this,
                0,
                it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        val previousIntent = Intent(this, MusicService::class.java).apply {
            action = "ACTION_PREVIOUS"
        }
        val previousPendingIntent = PendingIntent.getService(
            this,
            1,
            previousIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val playPauseIntent = Intent(this, MusicService::class.java).apply {
            action = "ACTION_PLAY_PAUSE"
        }
        val playPausePendingIntent = PendingIntent.getService(
            this,
            2,
            playPauseIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val nextIntent = Intent(this, MusicService::class.java).apply {
            action = "ACTION_NEXT"
        }
        val nextPendingIntent = PendingIntent.getService(
            this,
            3,
            nextIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, "music_channel")
            .setContentTitle(song?.title ?: "YMusic")
            .setContentText(song?.artist ?: "Ready")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_previous, "Previous", previousPendingIntent)
            .addAction(
                if (player.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (player.isPlaying) "Pause" else "Play",
                playPausePendingIntent
            )
            .addAction(android.R.drawable.ic_media_next, "Next", nextPendingIntent)
            .setStyle(
                MediaStyle()
                    .setMediaSession(mediaSession?.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .build()
    }
}
