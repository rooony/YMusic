package com.example.musicplayer;

/**
 * 播放模式，决定切歌时下一首/上一首的选取方式。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005\u00a8\u0006\u0006"}, d2 = {"Lcom/example/musicplayer/PlayMode;", "", "(Ljava/lang/String;I)V", "LIST_LOOP", "SHUFFLE", "SINGLE_LOOP", "app_debug"})
public enum PlayMode {
    /*public static final*/ LIST_LOOP /* = new LIST_LOOP() */,
    /*public static final*/ SHUFFLE /* = new SHUFFLE() */,
    /*public static final*/ SINGLE_LOOP /* = new SINGLE_LOOP() */;
    
    PlayMode() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.example.musicplayer.PlayMode> getEntries() {
        return null;
    }
}