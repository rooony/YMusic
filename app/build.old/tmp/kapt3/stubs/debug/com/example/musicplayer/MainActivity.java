package com.example.musicplayer;

/**
 * 应用入口 Activity：申请存储权限、绑定播放服务、收集 ViewModel 状态
 * 并渲染 Compose 主界面 [YMusicScreen]，同时轮询服务同步播放状态。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0018\u001a\u00020\tH\u0002J\b\u0010\u0019\u001a\u00020\u0004H\u0002J\u0012\u0010\u001a\u001a\u00020\t2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cH\u0014J\b\u0010\u001d\u001a\u00020\tH\u0014J\b\u0010\u001e\u001a\u00020\tH\u0014J\u001e\u0010\u001f\u001a\u00020\t2\u0006\u0010 \u001a\u00020!2\f\u0010\"\u001a\b\u0012\u0004\u0012\u00020!0#H\u0002J\u001c\u0010$\u001a\u00020\t2\u0012\u0010%\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\t0\bH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u0007\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\t\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u00020\f8BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0012\u001a\u00020\u00138BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0016\u0010\u0017\u001a\u0004\b\u0014\u0010\u0015\u00a8\u0006&"}, d2 = {"Lcom/example/musicplayer/MainActivity;", "Landroidx/activity/ComponentActivity;", "()V", "isBound", "", "musicService", "Lcom/example/musicplayer/service/MusicService;", "pendingServiceAction", "Lkotlin/Function1;", "", "permissionLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "", "requiredAudioPermission", "getRequiredAudioPermission", "()Ljava/lang/String;", "serviceConnection", "Landroid/content/ServiceConnection;", "viewModel", "Lcom/example/musicplayer/ui/MusicViewModel;", "getViewModel", "()Lcom/example/musicplayer/ui/MusicViewModel;", "viewModel$delegate", "Lkotlin/Lazy;", "bindMusicService", "hasAudioPermission", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onStart", "onStop", "playSong", "song", "Lcom/example/musicplayer/data/Song;", "list", "", "withService", "action", "app_debug"})
public final class MainActivity extends androidx.activity.ComponentActivity {
    
    /**
     * 主界面 ViewModel。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy viewModel$delegate = null;
    
    /**
     * 已绑定的播放服务实例；未绑定时为 null。
     */
    @org.jetbrains.annotations.Nullable()
    private com.example.musicplayer.service.MusicService musicService;
    
    /**
     * 是否已绑定服务。
     */
    private boolean isBound = false;
    
    /**
     * 服务尚未连接时暂存的待执行操作，连接成功后执行。
     */
    @org.jetbrains.annotations.Nullable()
    private kotlin.jvm.functions.Function1<? super com.example.musicplayer.service.MusicService, kotlin.Unit> pendingServiceAction;
    
    /**
     * 权限申请启动器：授权后初始化扫描；拒绝则结束加载遮罩。
     */
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<java.lang.String> permissionLauncher = null;
    
    /**
     * 服务连接回调：连接成功后同步播放模式并执行暂存的操作。
     */
    @org.jetbrains.annotations.NotNull()
    private final android.content.ServiceConnection serviceConnection = null;
    
    public MainActivity() {
        super(0);
    }
    
    /**
     * 主界面 ViewModel。
     */
    private final com.example.musicplayer.ui.MusicViewModel getViewModel() {
        return null;
    }
    
    private final java.lang.String getRequiredAudioPermission() {
        return null;
    }
    
    /**
     * 应用语言、初始化数据（含权限申请）、订阅状态并渲染界面。
     */
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    /**
     * 界面可见时绑定（并按需启动）播放服务。
     */
    @java.lang.Override()
    protected void onStart() {
    }
    
    /**
     * 界面不可见时解绑服务（服务本身继续在前台播放）。
     */
    @java.lang.Override()
    protected void onStop() {
    }
    
    /**
     * 以前台服务方式启动并绑定播放服务（已绑定时直接返回）。
     */
    private final void bindMusicService() {
    }
    
    /**
     * 检查是否已持有音频读取权限。
     */
    private final boolean hasAudioPermission() {
        return false;
    }
    
    /**
     * 服务已连接时立即执行 [action]；否则先触发绑定，
     * 连接成功后通过 [pendingServiceAction] 再执行。
     */
    private final void withService(kotlin.jvm.functions.Function1<? super com.example.musicplayer.service.MusicService, kotlin.Unit> action) {
    }
    
    /**
     * 播放 [list] 中的 [song]：把该列表设为播放队列并从这首歌开始播放，
     * 同时更新 UI 状态并记录最近播放。
     */
    private final void playSong(com.example.musicplayer.data.Song song, java.util.List<com.example.musicplayer.data.Song> list) {
    }
}