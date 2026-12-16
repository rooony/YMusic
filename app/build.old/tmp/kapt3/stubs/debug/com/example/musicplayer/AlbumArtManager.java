package com.example.musicplayer;

/**
 * 专辑封面管理器：从音频文件提取内嵌封面位图，
 * 并可把位图以 PNG 缓存到磁盘（cacheDir/album_art）。
 *
 * @property context 上下文
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\u0010\u0010\u000b\u001a\u0004\u0018\u00010\n2\u0006\u0010\f\u001a\u00020\rR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/example/musicplayer/AlbumArtManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "cacheBitmap", "", "fileName", "", "bitmap", "Landroid/graphics/Bitmap;", "getAlbumArtBitmap", "uri", "Landroid/net/Uri;", "app_debug"})
public final class AlbumArtManager {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    
    public AlbumArtManager(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * 读取音频文件内嵌的封面图（embeddedPicture）并解码为位图。
     *
     * @return 封面位图；文件无法读取或没有内嵌封面时返回 null
     */
    @org.jetbrains.annotations.Nullable()
    public final android.graphics.Bitmap getAlbumArtBitmap(@org.jetbrains.annotations.NotNull()
    android.net.Uri uri) {
        return null;
    }
    
    /**
     * 把位图以 PNG 格式缓存到磁盘（cacheDir/album_art/[fileName]），
     * 目录不存在时自动创建。
     */
    public final void cacheBitmap(@org.jetbrains.annotations.NotNull()
    java.lang.String fileName, @org.jetbrains.annotations.NotNull()
    android.graphics.Bitmap bitmap) {
    }
}