package com.example.musicplayer.service;

/**
 * 前台播放服务：基于 ExoPlayer 播放音乐，并维护播放队列、播放模式、
 * 音频焦点、蓝牙断连自动暂停、MediaSession（系统媒体控制）和常驻通知。
 *
 * 通过 [LocalBinder] 与 Activity 绑定交互，不使用跨进程 IPC。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u00ac\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010 \n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u001d\u0018\u00002\u00020\u0001:\u0001VB\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u001c\u001a\u00020\u001dH\u0002J\u0010\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\u0019H\u0002J\b\u0010!\u001a\u00020\"H\u0002J\b\u0010#\u001a\u00020\u001dH\u0002J\b\u0010$\u001a\u00020%H\u0002J\u0006\u0010&\u001a\u00020\'J\b\u0010(\u001a\u0004\u0018\u00010\u0019J\u0006\u0010)\u001a\u00020\'J\u0006\u0010*\u001a\u00020\u000eJ\f\u0010+\u001a\b\u0012\u0004\u0012\u00020\u00190,J\u0006\u0010-\u001a\u00020.J\u0006\u0010/\u001a\u000200J\u0012\u00101\u001a\u0004\u0018\u00010\u00122\u0006\u0010 \u001a\u00020\u0019H\u0002J\u0012\u00102\u001a\u0004\u0018\u0001032\u0006\u00104\u001a\u000205H\u0002J\n\u00106\u001a\u0004\u0018\u00010\u0012H\u0002J\u0012\u00107\u001a\u0002082\b\u00109\u001a\u0004\u0018\u00010:H\u0016J\b\u0010;\u001a\u00020\u001dH\u0016J\b\u0010<\u001a\u00020\u001dH\u0016J\"\u0010=\u001a\u00020\f2\b\u00109\u001a\u0004\u0018\u00010:2\u0006\u0010>\u001a\u00020\f2\u0006\u0010?\u001a\u00020\fH\u0016J\b\u0010@\u001a\u00020\u001dH\u0002J\u0018\u0010A\u001a\u00020\u001d2\u0006\u0010B\u001a\u00020\f2\b\b\u0002\u0010C\u001a\u00020\'J\u0006\u0010D\u001a\u00020\u001dJ\u0006\u0010E\u001a\u00020\u001dJ\b\u0010F\u001a\u00020\u001dH\u0002J&\u0010G\u001a\u00020\u001d2\u0006\u0010H\u001a\u00020\'2\f\u0010I\u001a\b\u0012\u0004\u0012\u00020\u00190,2\b\b\u0002\u0010J\u001a\u00020\'J&\u0010K\u001a\u00020\u001d2\f\u0010I\u001a\b\u0012\u0004\u0012\u00020\u00190,2\u0006\u0010H\u001a\u00020\'2\b\b\u0002\u0010J\u001a\u00020\'J\u000e\u0010L\u001a\u00020\u001d2\u0006\u0010J\u001a\u00020\'J\u000e\u0010M\u001a\u00020\u001d2\u0006\u0010N\u001a\u00020\u000eJ\u001e\u0010O\u001a\u00020\u001d2\f\u0010I\u001a\b\u0012\u0004\u0012\u00020\u00190,2\b\b\u0002\u0010P\u001a\u00020\fJ\u000e\u0010Q\u001a\u00020\u001d2\u0006\u0010R\u001a\u00020.J\u0006\u0010S\u001a\u00020\u001dJ\b\u0010T\u001a\u00020\u001dH\u0002J\b\u0010U\u001a\u00020\u001dH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00060\nR\u00020\u0000X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00190\u0018X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006W"}, d2 = {"Lcom/example/musicplayer/service/MusicService;", "Landroid/app/Service;", "()V", "audioDeviceCallback", "Landroid/media/AudioDeviceCallback;", "audioFocusRequest", "Landroid/media/AudioFocusRequest;", "audioManager", "Landroid/media/AudioManager;", "binder", "Lcom/example/musicplayer/service/MusicService$LocalBinder;", "currentIndex", "", "currentMode", "Lcom/example/musicplayer/PlayMode;", "localStateManager", "Lcom/example/musicplayer/LocalStateManager;", "logoBitmap", "Landroid/graphics/Bitmap;", "mediaSession", "Landroid/support/v4/media/session/MediaSessionCompat;", "player", "Landroidx/media3/exoplayer/ExoPlayer;", "queue", "", "Lcom/example/musicplayer/data/Song;", "settingsManager", "Lcom/example/musicplayer/SettingsManager;", "abandonAudioFocus", "", "buildMediaMetadata", "Landroid/support/v4/media/MediaMetadataCompat;", "song", "createNotification", "Landroid/app/Notification;", "createNotificationChannel", "createSessionActivityPendingIntent", "Landroid/app/PendingIntent;", "getCurrentPositionMs", "", "getCurrentSong", "getDurationMs", "getPlayMode", "getQueue", "", "getVolume", "", "isPlaying", "", "loadArtworkBitmap", "loadEmbeddedArtwork", "", "uriString", "", "logoArtworkBitmap", "onBind", "Landroid/os/IBinder;", "intent", "Landroid/content/Intent;", "onCreate", "onDestroy", "onStartCommand", "flags", "startId", "pausePlayback", "playAt", "index", "autoSeekMs", "playNext", "playPrevious", "requestAudioFocus", "restoreFromSavedState", "songId", "songs", "positionMs", "restoreQueuePaused", "seekTo", "setPlayMode", "mode", "setQueue", "startIndex", "setVolume", "value", "togglePlayPause", "updateNotification", "updatePlaybackState", "LocalBinder", "app_debug"})
public final class MusicService extends android.app.Service {
    
    /**
     * 本地 Binder，供 Activity 绑定后拿到服务实例。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.service.MusicService.LocalBinder binder = null;
    
    /**
     * ExoPlayer 播放器实例。
     */
    private androidx.media3.exoplayer.ExoPlayer player;
    
    /**
     * 系统媒体会话，向锁屏、通知、蓝牙等发布元数据与播放状态。
     */
    @org.jetbrains.annotations.Nullable()
    private android.support.v4.media.session.MediaSessionCompat mediaSession;
    
    /**
     * 播放状态持久化管理器。
     */
    private com.example.musicplayer.LocalStateManager localStateManager;
    
    /**
     * 应用设置管理器。
     */
    private com.example.musicplayer.SettingsManager settingsManager;
    
    /**
     * 当前播放队列（内存中，按播放顺序排列）。
     */
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.example.musicplayer.data.Song> queue = null;
    
    /**
     * 当前播放歌曲在 [queue] 中的下标；未播放时为 -1。
     */
    private int currentIndex = -1;
    
    /**
     * 当前播放模式。
     */
    @org.jetbrains.annotations.NotNull()
    private com.example.musicplayer.PlayMode currentMode = com.example.musicplayer.PlayMode.LIST_LOOP;
    
    /**
     * 系统音频管理器（焦点请求与设备监听）。
     */
    private android.media.AudioManager audioManager;
    
    /**
     * 当前的音频焦点请求；为 null 表示当前未持有焦点。
     */
    @org.jetbrains.annotations.Nullable()
    private android.media.AudioFocusRequest audioFocusRequest;
    
    /**
     * 蓝牙音频设备移除时自动暂停播放（如耳机 / 音箱断开连接）。
     * 使用 [AudioManager.registerAudioDeviceCallback]，因此无需蓝牙权限。
     */
    @org.jetbrains.annotations.NotNull()
    private final android.media.AudioDeviceCallback audioDeviceCallback = null;
    
    /**
     * 应用 Logo 位图缓存：无封面歌曲的 MediaSession 封面回退图。
     */
    @org.jetbrains.annotations.Nullable()
    private android.graphics.Bitmap logoBitmap;
    
    public MusicService() {
        super();
    }
    
    /**
     * 初始化播放器、音频焦点、媒体会话并进入前台。
     */
    @java.lang.Override()
    public void onCreate() {
    }
    
    /**
     * 绑定入口：返回本地 Binder。
     */
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public android.os.IBinder onBind(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
        return null;
    }
    
    /**
     * 处理通知栏按钮发出的控制指令
     * （ACTION_PREVIOUS / ACTION_PLAY_PAUSE / ACTION_NEXT）。
     */
    @java.lang.Override()
    public int onStartCommand(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent, int flags, int startId) {
        return 0;
    }
    
    /**
     * 服务销毁前把当前播放状态（歌曲、进度、队列）持久化，
     * 并释放媒体会话、音频焦点、设备回调和播放器。
     */
    @java.lang.Override()
    public void onDestroy() {
    }
    
    /**
     * 为音乐播放请求音频焦点。其他应用获得媒体焦点时——无论是
     * 永久丢失（AUDIOFOCUS_LOSS）还是短暂丢失
     * （AUDIOFOCUS_LOSS_TRANSIENT）——都暂停播放；
     * 不会自动恢复，由用户手动继续。
     */
    private final void requestAudioFocus() {
    }
    
    /**
     * 释放音频焦点请求（如永久丢失或服务销毁时）。
     */
    private final void abandonAudioFocus() {
    }
    
    /**
     * 设置播放模式并持久化。
     */
    public final void setPlayMode(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.PlayMode mode) {
    }
    
    /**
     * 返回当前播放模式。
     */
    @org.jetbrains.annotations.NotNull()
    public final com.example.musicplayer.PlayMode getPlayMode() {
        return null;
    }
    
    /**
     * 替换整个播放队列，并从 [startIndex] 开始立即播放。
     * 传入空列表时停止播放并清空持久化的队列。
     */
    public final void setQueue(@org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> songs, int startIndex) {
    }
    
    /**
     * 返回当前队列的副本。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.musicplayer.data.Song> getQueue() {
        return null;
    }
    
    /**
     * 按启动时恢复的场景加载保存的队列和当前歌曲，但不开始播放，
     * 用户点播放键即可从保存的进度继续。
     */
    public final void restoreQueuePaused(@org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> songs, long songId, long positionMs) {
    }
    
    /**
     * 从保存的状态恢复播放：定位 [songId] 并从头（或 [positionMs]）开始播放；
     * 队列中找不到该歌曲时从第一首开始播放整个队列。
     */
    public final void restoreFromSavedState(long songId, @org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> songs, long positionMs) {
    }
    
    /**
     * 播放队列中下标为 [index] 的歌曲，并持久化当前歌曲和队列。
     *
     * @param autoSeekMs 起始进度（毫秒），大于 0 时跳到该进度播放
     */
    public final void playAt(int index, long autoSeekMs) {
    }
    
    /**
     * 按当前播放模式播放下一首：
     * 列表循环顺序前进、随机模式随机选取（避免重复当前曲）、
     * 单曲循环重播当前曲。
     */
    public final void playNext() {
    }
    
    /**
     * 按当前播放模式播放上一首：
     * 列表循环顺序后退（到头则到末尾）、随机模式随机选取（避免重复当前曲）、
     * 单曲循环重播当前曲。
     */
    public final void playPrevious() {
    }
    
    /**
     * 切换播放 / 暂停状态，并同步系统媒体会话和通知。
     */
    public final void togglePlayPause() {
    }
    
    /**
     * 返回是否正在播放。
     */
    public final boolean isPlaying() {
        return false;
    }
    
    /**
     * 暂停播放（仅在正在播放时生效），并同步媒体会话和通知。
     */
    private final void pausePlayback() {
    }
    
    /**
     * 返回当前播放的歌曲；队列为空或下标无效时返回 null。
     */
    @org.jetbrains.annotations.Nullable()
    public final com.example.musicplayer.data.Song getCurrentSong() {
        return null;
    }
    
    /**
     * 返回当前播放进度（毫秒）。
     */
    public final long getCurrentPositionMs() {
        return 0L;
    }
    
    /**
     * 返回当前歌曲总时长（毫秒）。
     */
    public final long getDurationMs() {
        return 0L;
    }
    
    /**
     * 跳转到指定进度（毫秒），负值忽略。
     */
    public final void seekTo(long positionMs) {
    }
    
    /**
     * 设置播放音量（0f ~ 1f，越界自动收敛），
     * 同时保存到设置中供下次启动恢复。
     */
    public final void setVolume(float value) {
    }
    
    /**
     * 返回当前播放音量。
     */
    public final float getVolume() {
        return 0.0F;
    }
    
    /**
     * 构建发布给系统的媒体元数据（标题、歌手、专辑、时长、封面）。
     * 锁屏、通知栏、蓝牙设备和 Android Auto 都从这里读取。
     */
    private final android.support.v4.media.MediaMetadataCompat buildMediaMetadata(com.example.musicplayer.data.Song song) {
        return null;
    }
    
    /**
     * 读取应用 Logo（logo_new_11）位图，解码一次后复用。
     */
    private final android.graphics.Bitmap logoArtworkBitmap() {
        return null;
    }
    
    /**
     * 加载歌曲封面位图：优先从 [Song.albumArtUri] 读取，
     * 失败或为空时回退读取音频文件内嵌的封面图。
     */
    private final android.graphics.Bitmap loadArtworkBitmap(com.example.musicplayer.data.Song song) {
        return null;
    }
    
    /**
     * 读取音频文件内嵌的封面图字节；无法读取时返回 null。
     */
    private final byte[] loadEmbeddedArtwork(java.lang.String uriString) {
        return null;
    }
    
    /**
     * 把播放状态（播放/暂停/缓冲、进度、倍速）发布到系统，
     * 使系统媒体控制能显示进度条和正确的播放/暂停按钮。
     */
    private final void updatePlaybackState() {
    }
    
    /**
     * 构建点击通知跳回主界面的 PendingIntent（SingleTop 方式）。
     */
    private final android.app.PendingIntent createSessionActivityPendingIntent() {
        return null;
    }
    
    /**
     * 播放状态变化后刷新常驻通知。
     */
    private final void updateNotification() {
    }
    
    /**
     * 创建播放通知渠道（Android 8.0+ 需要）。
     */
    private final void createNotificationChannel() {
    }
    
    /**
     * 构建常驻播放通知：显示当前歌曲信息、上一首/播放暂停/下一首按钮，
     * 并通过 MediaStyle 挂接媒体会话（进度条跟随播放状态）。
     */
    private final android.app.Notification createNotification() {
        return null;
    }
    
    /**
     * 本地 Binder：把服务实例暴露给绑定的 Activity。
     */
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0003\u001a\u00020\u0004\u00a8\u0006\u0005"}, d2 = {"Lcom/example/musicplayer/service/MusicService$LocalBinder;", "Landroid/os/Binder;", "(Lcom/example/musicplayer/service/MusicService;)V", "getService", "Lcom/example/musicplayer/service/MusicService;", "app_debug"})
    public final class LocalBinder extends android.os.Binder {
        
        public LocalBinder() {
            super();
        }
        
        /**
         * 返回 [MusicService] 实例。
         */
        @org.jetbrains.annotations.NotNull()
        public final com.example.musicplayer.service.MusicService getService() {
            return null;
        }
    }
}