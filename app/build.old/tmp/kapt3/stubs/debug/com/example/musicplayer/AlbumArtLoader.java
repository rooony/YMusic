package com.example.musicplayer;

/**
 * 为歌曲列表加载小尺寸、降采样后的专辑封面。
 *
 * 在后台线程读取媒体文件，并用信号量限制并发，避免长列表
 * 一次性创建成百上千个 MediaMetadataRetriever 实例。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0004\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\"\u0010\u000b\u001a\u0004\u0018\u00010\b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0004H\u0002J\u001a\u0010\u0011\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0010\u001a\u00020\u0004H\u0002J(\u0010\u0014\u001a\u0004\u0018\u00010\b2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0004H\u0086@\u00a2\u0006\u0002\u0010\u0015J\u001a\u0010\u0016\u001a\u0004\u0018\u00010\u00132\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/example/musicplayer/AlbumArtLoader;", "", "()V", "MAX_CACHE_ENTRIES", "", "cache", "Landroid/util/LruCache;", "", "Landroid/graphics/Bitmap;", "semaphore", "Lkotlinx/coroutines/sync/Semaphore;", "decode", "song", "Lcom/example/musicplayer/data/Song;", "context", "Landroid/content/Context;", "targetSizePx", "decodeSampled", "data", "", "load", "(Landroid/content/Context;Lcom/example/musicplayer/data/Song;ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "readArtworkBytes", "app_debug"})
public final class AlbumArtLoader {
    
    /**
     * LRU 缓存最多缓存的封面数量。
     */
    private static final int MAX_CACHE_ENTRIES = 48;
    
    /**
     * 按 song.id 缓存已解码的封面位图。
     */
    @org.jetbrains.annotations.NotNull()
    private static final android.util.LruCache<java.lang.Long, android.graphics.Bitmap> cache = null;
    
    /**
     * 限制同时读取封面的并发数（最多 3 个）。
     */
    @org.jetbrains.annotations.NotNull()
    private static final kotlinx.coroutines.sync.Semaphore semaphore = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.musicplayer.AlbumArtLoader INSTANCE = null;
    
    private AlbumArtLoader() {
        super();
    }
    
    /**
     * 加载指定歌曲的专辑封面（先查缓存）。
     *
     * @param targetSizePx 目标边长（像素），解码时会降采样到接近该尺寸
     * @return 封面位图；歌曲没有封面时返回 null
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object load(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.Song song, int targetSizePx, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super android.graphics.Bitmap> $completion) {
        return null;
    }
    
    /**
     * 读取原始封面字节并按目标尺寸解码。
     */
    private final android.graphics.Bitmap decode(com.example.musicplayer.data.Song song, android.content.Context context, int targetSizePx) {
        return null;
    }
    
    /**
     * 读取封面原始字节：优先从 [Song.albumArtUri] 读取；
     * 失败或为空时回退读取音频文件内嵌的封面图（embeddedPicture）。
     */
    private final byte[] readArtworkBytes(com.example.musicplayer.data.Song song, android.content.Context context) {
        return null;
    }
    
    /**
     * 按目标尺寸对原始字节做降采样解码：先探测图片边界，
     * 计算合适的 inSampleSize，再用 RGB_565（无透明通道，
     * 内存减半）解码出缩略图。
     */
    private final android.graphics.Bitmap decodeSampled(byte[] data, int targetSizePx) {
        return null;
    }
}