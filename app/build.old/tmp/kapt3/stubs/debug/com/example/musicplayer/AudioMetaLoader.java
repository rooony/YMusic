package com.example.musicplayer;

/**
 * 在后台线程加载歌曲的 [AudioMeta]。
 *
 * 码率由文件大小和 MediaStore 时长推算的平均值（各 API 版本均可用，
 * 对 VBR 文件比标称头信息更接近真实值）；类型即文件扩展名。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0007J\u0017\u0010\b\u001a\u0004\u0018\u00010\t2\u0006\u0010\n\u001a\u00020\u000bH\u0002\u00a2\u0006\u0002\u0010\f\u00a8\u0006\r"}, d2 = {"Lcom/example/musicplayer/AudioMetaLoader;", "", "()V", "load", "Lcom/example/musicplayer/AudioMeta;", "song", "Lcom/example/musicplayer/data/Song;", "(Lcom/example/musicplayer/data/Song;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "readSampleRate", "", "path", "", "(Ljava/lang/String;)Ljava/lang/Integer;", "app_debug"})
public final class AudioMetaLoader {
    @org.jetbrains.annotations.NotNull()
    public static final com.example.musicplayer.AudioMetaLoader INSTANCE = null;
    
    private AudioMetaLoader() {
        super();
    }
    
    /**
     * 加载指定歌曲的音频元数据。
     *
     * @return 没有（可识别的）扩展名时返回 null
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object load(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.Song song, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.example.musicplayer.AudioMeta> $completion) {
        return null;
    }
    
    /**
     * 通过 [MediaExtractor] 读取音频采样率（Hz）。
     *
     * @return 无法读取（如格式不支持或采样率缺失）时返回 null
     */
    private final java.lang.Integer readSampleRate(java.lang.String path) {
        return null;
    }
}