package com.example.musicplayer.ui;

/**
 * 主界面 ViewModel：持有全部 UI 状态（StateFlow），封装歌曲扫描、
 * 收藏 / 最近播放 / 歌单 / 排除目录的读写，以及各设置的持久化。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u00b8\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\"\n\u0002\b\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u001b\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u0002\n\u0002\b\u001a\n\u0002\u0018\u0002\n\u0002\b\u001d\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u000e\u0010w\u001a\u00020x2\u0006\u0010y\u001a\u00020\u0013J\u0016\u0010z\u001a\u00020x2\u0006\u0010{\u001a\u00020\u00132\u0006\u0010|\u001a\u00020\u0010J\u0006\u0010}\u001a\u00020xJ\u001c\u0010~\u001a\u00020x2\u0006\u0010\u007f\u001a\u00020\u00132\f\u0010q\u001a\b\u0012\u0004\u0012\u00020\u00100\u0007J\u000f\u0010\u0080\u0001\u001a\u00020x2\u0006\u0010\u007f\u001a\u00020\u0013J\u0007\u0010\u0081\u0001\u001a\u000203J\f\u0010I\u001a\b\u0012\u0004\u0012\u00020\u00100\u0007J\u0015\u0010\u0082\u0001\u001a\b\u0012\u0004\u0012\u00020\u00100\u00072\u0006\u0010\u007f\u001a\u00020\u0013J\u0007\u0010\u0083\u0001\u001a\u00020xJ\u0007\u0010\u0084\u0001\u001a\u00020xJ\u000f\u0010\u0085\u0001\u001a\u00020x2\u0006\u0010|\u001a\u00020\u0010J\u0010\u0010\u0086\u0001\u001a\u00020xH\u0082@\u00a2\u0006\u0003\u0010\u0087\u0001J\u0007\u0010\u0088\u0001\u001a\u00020xJ\u0007\u0010\u0089\u0001\u001a\u00020xJ\u0007\u0010\u008a\u0001\u001a\u00020xJ\u0007\u0010\u008b\u0001\u001a\u00020xJ\u000f\u0010\u008c\u0001\u001a\u00020x2\u0006\u0010y\u001a\u00020\u0013J\u0010\u0010\u008d\u0001\u001a\u00020x2\u0007\u0010\u008e\u0001\u001a\u00020\u000eJ\u0019\u0010\u008f\u0001\u001a\u00020x2\u0007\u0010\u0090\u0001\u001a\u00020/2\u0007\u0010\u0091\u0001\u001a\u00020/J\u0014\u0010\u0092\u0001\u001a\u000f\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000e0\u0093\u0001J\t\u0010\u0094\u0001\u001a\u00020xH\u0002J\u001a\u0010\u0095\u0001\u001a\u00020x2\b\u0010|\u001a\u0004\u0018\u00010\u00102\u0007\u0010\u0096\u0001\u001a\u00020\u000eJ\u0010\u0010\u0097\u0001\u001a\u00020x2\u0007\u0010\u0098\u0001\u001a\u00020\fJ\u0011\u0010\u0099\u0001\u001a\u00020x2\b\u0010|\u001a\u0004\u0018\u00010\u0010J\u000f\u0010\u009a\u0001\u001a\u00020x2\u0006\u0010L\u001a\u00020\fJ\u0010\u0010\u009b\u0001\u001a\u00020x2\u0007\u0010\u009c\u0001\u001a\u00020\u0013J\u0010\u0010\u009d\u0001\u001a\u00020x2\u0007\u0010\u009e\u0001\u001a\u00020!J\u0010\u0010\u009f\u0001\u001a\u00020x2\u0007\u0010\u0098\u0001\u001a\u00020\u0013J\u0018\u0010\u00a0\u0001\u001a\u00020x2\u0007\u0010\u0096\u0001\u001a\u00020\u000e2\u0006\u0010@\u001a\u00020\u000eJ\u0015\u0010\u00a1\u0001\u001a\u00020x2\f\u0010a\u001a\b\u0012\u0004\u0012\u00020\u00100\u0007J\u0010\u0010\u00a2\u0001\u001a\u00020x2\u0007\u0010\u00a3\u0001\u001a\u00020\u0013J\u0010\u0010\u00a4\u0001\u001a\u00020x2\u0007\u0010\u0098\u0001\u001a\u00020\fJ\u0010\u0010\u00a5\u0001\u001a\u00020x2\u0007\u0010\u0098\u0001\u001a\u00020\fJ\u0010\u0010\u00a6\u0001\u001a\u00020x2\u0007\u0010\u0098\u0001\u001a\u00020\fJ\u0010\u0010\u00a7\u0001\u001a\u00020x2\u0007\u0010\u00a8\u0001\u001a\u00020/J\u0010\u0010\u00a9\u0001\u001a\u00020x2\u0007\u0010\u0098\u0001\u001a\u000201J\u0007\u0010\u00aa\u0001\u001a\u00020xJ\u000f\u0010\u00ab\u0001\u001a\u00020x2\u0006\u0010|\u001a\u00020\u0010J\u0007\u0010\u00ac\u0001\u001a\u00020xJ\u001f\u0010\u00ad\u0001\u001a\u00020x2\r\u0010\u00ae\u0001\u001a\b\u0012\u0004\u0012\u00020\u00100\u0007H\u0082@\u00a2\u0006\u0003\u0010\u00af\u0001R\u001a\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000e0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u000f\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00100\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u000e0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000e0\u00150\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0016\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0017\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u00130\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u001d\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u001e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u001f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010 \u001a\b\u0012\u0004\u0012\u00020!0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\"\u001a\b\u0012\u0004\u0012\u00020\u00130\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010#\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020$0\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010%\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010&\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\'0\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010(\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010)\u001a\b\u0012\u0004\u0012\u00020\u00130\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010*\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010+\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010,\u001a\b\u0012\u0004\u0012\u00020\f0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010-\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010.\u001a\b\u0012\u0004\u0012\u00020/0\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u00100\u001a\b\u0012\u0004\u0012\u0002010\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u00102\u001a\u000203X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u00104\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\b6\u00107R\u001d\u00108\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\b9\u00107R\u0017\u0010:\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\b;\u00107R\u0017\u0010<\u001a\b\u0012\u0004\u0012\u00020\u000e05\u00a2\u0006\b\n\u0000\u001a\u0004\b=\u00107R\u0019\u0010>\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u001005\u00a2\u0006\b\n\u0000\u001a\u0004\b?\u00107R\u0017\u0010@\u001a\b\u0012\u0004\u0012\u00020\u000e05\u00a2\u0006\b\n\u0000\u001a\u0004\bA\u00107R\u001d\u0010B\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\bC\u00107R\u001d\u0010D\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000e0\u001505\u00a2\u0006\b\n\u0000\u001a\u0004\bE\u00107R\u001d\u0010F\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\bG\u00107R\u001d\u0010H\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\bI\u00107R\u0017\u0010J\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bJ\u00107R\u0017\u0010K\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bK\u00107R\u0017\u0010L\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bL\u00107R\u0017\u0010M\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bM\u00107R\u0017\u0010N\u001a\b\u0012\u0004\u0012\u00020\u001305\u00a2\u0006\b\n\u0000\u001a\u0004\bO\u00107R\u000e\u0010P\u001a\u00020QX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010R\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\bS\u00107R\u0019\u0010T\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u001f05\u00a2\u0006\b\n\u0000\u001a\u0004\bU\u00107R\u0017\u0010V\u001a\b\u0012\u0004\u0012\u00020!05\u00a2\u0006\b\n\u0000\u001a\u0004\bW\u00107R\u0017\u0010X\u001a\b\u0012\u0004\u0012\u00020\u001305\u00a2\u0006\b\n\u0000\u001a\u0004\bY\u00107R\u000e\u0010Z\u001a\u00020[X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\\\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020$0\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\b]\u00107R\u0016\u0010^\u001a\n `*\u0004\u0018\u00010_0_X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010a\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\bb\u00107R\u001d\u0010c\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\bd\u00107R\u000e\u0010e\u001a\u00020fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010g\u001a\b\u0012\u0004\u0012\u00020\u001305\u00a2\u0006\b\n\u0000\u001a\u0004\bh\u00107R\u000e\u0010i\u001a\u00020jX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010k\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bl\u00107R\u0017\u0010m\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bn\u00107R\u0017\u0010o\u001a\b\u0012\u0004\u0012\u00020\f05\u00a2\u0006\b\n\u0000\u001a\u0004\bp\u00107R\u001d\u0010q\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000705\u00a2\u0006\b\n\u0000\u001a\u0004\br\u00107R\u0017\u0010s\u001a\b\u0012\u0004\u0012\u00020/05\u00a2\u0006\b\n\u0000\u001a\u0004\bt\u00107R\u0017\u0010u\u001a\b\u0012\u0004\u0012\u00020105\u00a2\u0006\b\n\u0000\u001a\u0004\bv\u00107\u00a8\u0006\u00b0\u0001"}, d2 = {"Lcom/example/musicplayer/ui/MusicViewModel;", "Landroidx/lifecycle/AndroidViewModel;", "application", "Landroid/app/Application;", "(Landroid/app/Application;)V", "_albums", "Lkotlinx/coroutines/flow/MutableStateFlow;", "", "Lcom/example/musicplayer/AlbumInfo;", "_artists", "Lcom/example/musicplayer/ArtistInfo;", "_autoPlay", "", "_currentPositionMs", "", "_currentSong", "Lcom/example/musicplayer/data/Song;", "_durationMs", "_excludedFolders", "", "_favoriteIds", "", "_favoriteSongs", "_filteredSongs", "_isDark", "_isLoading", "_isPlaying", "_isScanning", "_language", "_musicFolders", "_pendingServiceRestore", "Lcom/example/musicplayer/ui/PendingServiceRestore;", "_playMode", "Lcom/example/musicplayer/PlayMode;", "_playingAnimationMode", "_playlists", "Lcom/example/musicplayer/Playlist;", "_queue", "_recentRaw", "Lcom/example/musicplayer/data/RecentSong;", "_recentSongs", "_searchText", "_showAlbumArt", "_showPath", "_showPlayingAnimation", "_songs", "_themeColor", "", "_volume", "", "albumArtManager", "Lcom/example/musicplayer/AlbumArtManager;", "albums", "Lkotlinx/coroutines/flow/StateFlow;", "getAlbums", "()Lkotlinx/coroutines/flow/StateFlow;", "artists", "getArtists", "autoPlay", "getAutoPlay", "currentPositionMs", "getCurrentPositionMs", "currentSong", "getCurrentSong", "durationMs", "getDurationMs", "excludedFolders", "getExcludedFolders", "favoriteIds", "getFavoriteIds", "favoriteSongs", "getFavoriteSongs", "filteredSongs", "getFilteredSongs", "isDark", "isLoading", "isPlaying", "isScanning", "language", "getLanguage", "localStateManager", "Lcom/example/musicplayer/LocalStateManager;", "musicFolders", "getMusicFolders", "pendingServiceRestore", "getPendingServiceRestore", "playMode", "getPlayMode", "playingAnimationMode", "getPlayingAnimationMode", "playlistManager", "Lcom/example/musicplayer/PlaylistManager;", "playlists", "getPlaylists", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "queue", "getQueue", "recentSongs", "getRecentSongs", "repository", "Lcom/example/musicplayer/data/SongRepository;", "searchText", "getSearchText", "settingsManager", "Lcom/example/musicplayer/SettingsManager;", "showAlbumArt", "getShowAlbumArt", "showPath", "getShowPath", "showPlayingAnimation", "getShowPlayingAnimation", "songs", "getSongs", "themeColor", "getThemeColor", "volume", "getVolume", "addExcludedFolder", "", "path", "addSongToPlaylist", "playlistName", "song", "clearFavorites", "createPlaylist", "name", "deletePlaylist", "getAlbumArtManager", "getPlaylistByName", "initialize", "markLoadingFinished", "markRecentPlay", "performScan", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "refreshExcludedFolders", "refreshFavorites", "refreshRecent", "refreshSongs", "removeExcludedFolder", "removeSongFromQueue", "songId", "reorderQueue", "fromIndex", "toIndex", "restorePlaybackState", "Lkotlin/Pair;", "restoreSavedPlayback", "saveSongState", "positionMs", "setAutoPlay", "value", "setCurrentSong", "setIsPlaying", "setLanguage", "languageCode", "setPlayMode", "mode", "setPlayingAnimationMode", "setProgress", "setQueue", "setSearchText", "text", "setShowAlbumArt", "setShowPath", "setShowPlayingAnimation", "setThemeColor", "color", "setVolume", "sortQueueByTitle", "toggleFavorite", "toggleTheme", "updateDerived", "list", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class MusicViewModel extends androidx.lifecycle.AndroidViewModel {
    
    /**
     * 通用 SharedPreferences（`ymusic_pref`）。
     */
    private final android.content.SharedPreferences prefs = null;
    
    /**
     * 播放状态持久化管理器。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.LocalStateManager localStateManager = null;
    
    /**
     * 歌单管理器。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.PlaylistManager playlistManager = null;
    
    /**
     * 专辑封面管理器。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.AlbumArtManager albumArtManager = null;
    
    /**
     * 应用设置管理器。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.SettingsManager settingsManager = null;
    
    /**
     * 数据仓库：媒体库扫描 + Room 读写。
     */
    @org.jetbrains.annotations.NotNull()
    private final com.example.musicplayer.data.SongRepository repository = null;
    
    /**
     * 全部歌曲（本次扫描结果，内存态）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.data.Song>> _songs = null;
    
    /**
     * 全部歌曲（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> songs = null;
    
    /**
     * 按 [searchText] 过滤后的歌曲列表。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.data.Song>> _filteredSongs = null;
    
    /**
     * 按 [searchText] 过滤后的歌曲列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> filteredSongs = null;
    
    /**
     * 收藏的歌曲列表（由全量列表与收藏 ID 派生）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.data.Song>> _favoriteSongs = null;
    
    /**
     * 收藏的歌曲列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> favoriteSongs = null;
    
    /**
     * 当前播放的歌曲；未播放为 null。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.example.musicplayer.data.Song> _currentSong = null;
    
    /**
     * 当前播放的歌曲（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.musicplayer.data.Song> currentSong = null;
    
    /**
     * 是否正在播放。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _isPlaying = null;
    
    /**
     * 是否正在播放（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isPlaying = null;
    
    /**
     * 已收藏歌曲的 ID 集合。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.Set<java.lang.Long>> _favoriteIds = null;
    
    /**
     * 已收藏歌曲的 ID 集合（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.Set<java.lang.Long>> favoriteIds = null;
    
    /**
     * 最近播放的歌曲列表（由数据库记录映射回歌曲）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.data.Song>> _recentSongs = null;
    
    /**
     * 最近播放的歌曲列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> recentSongs = null;
    
    /**
     * 数据库中的最近播放原始记录（含可能已不存在的歌曲）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.data.RecentSong>> _recentRaw = null;
    
    /**
     * 搜索框文本。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.String> _searchText = null;
    
    /**
     * 搜索框文本（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.String> searchText = null;
    
    /**
     * 已排除目录列表。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<java.lang.String>> _excludedFolders = null;
    
    /**
     * 已排除目录列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<java.lang.String>> excludedFolders = null;
    
    /**
     * 包含音乐的目录列表（从歌曲路径聚合而来）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<java.lang.String>> _musicFolders = null;
    
    /**
     * 包含音乐的目录列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<java.lang.String>> musicFolders = null;
    
    /**
     * 待恢复到播放服务的状态；扫描完成后设置一次。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.example.musicplayer.ui.PendingServiceRestore> _pendingServiceRestore = null;
    
    /**
     * 待恢复到播放服务的状态（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.musicplayer.ui.PendingServiceRestore> pendingServiceRestore = null;
    
    /**
     * 是否深色模式。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _isDark = null;
    
    /**
     * 是否深色模式（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isDark = null;
    
    /**
     * 专辑聚合列表。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.AlbumInfo>> _albums = null;
    
    /**
     * 专辑聚合列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.AlbumInfo>> albums = null;
    
    /**
     * 歌手聚合列表。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.ArtistInfo>> _artists = null;
    
    /**
     * 歌手聚合列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.ArtistInfo>> artists = null;
    
    /**
     * 当前播放队列（UI 侧副本，与服务同步）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.data.Song>> _queue = null;
    
    /**
     * 当前播放队列（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> queue = null;
    
    /**
     * 当前播放进度（毫秒），由轮询更新。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Long> _currentPositionMs = null;
    
    /**
     * 当前播放进度（毫秒）（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Long> currentPositionMs = null;
    
    /**
     * 当前歌曲总时长（毫秒）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Long> _durationMs = null;
    
    /**
     * 当前歌曲总时长（毫秒）（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Long> durationMs = null;
    
    /**
     * 播放模式。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.example.musicplayer.PlayMode> _playMode = null;
    
    /**
     * 播放模式（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.musicplayer.PlayMode> playMode = null;
    
    /**
     * 歌单列表。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.musicplayer.Playlist>> _playlists = null;
    
    /**
     * 歌单列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.Playlist>> playlists = null;
    
    /**
     * 播放音量（0f ~ 1f）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Float> _volume = null;
    
    /**
     * 播放音量（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Float> volume = null;
    
    /**
     * 是否自动播放（播完自动切下一首）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _autoPlay = null;
    
    /**
     * 是否自动播放（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> autoPlay = null;
    
    /**
     * 列表是否显示专辑封面。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _showAlbumArt = null;
    
    /**
     * 列表是否显示专辑封面（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> showAlbumArt = null;
    
    /**
     * 列表是否显示歌曲路径。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _showPath = null;
    
    /**
     * 列表是否显示歌曲路径（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> showPath = null;
    
    /**
     * 正在播放动画模式："gif" 或 "frame"。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.String> _playingAnimationMode = null;
    
    /**
     * 正在播放动画模式（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.String> playingAnimationMode = null;
    
    /**
     * 是否显示正在播放动画。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _showPlayingAnimation = null;
    
    /**
     * 是否显示正在播放动画（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> showPlayingAnimation = null;
    
    /**
     * 主题色（ARGB）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Integer> _themeColor = null;
    
    /**
     * 主题色（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Integer> themeColor = null;
    
    /**
     * 界面语言代码。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.String> _language = null;
    
    /**
     * 界面语言代码（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.String> language = null;
    
    /**
     * 启动加载是否尚未完成（加载遮罩可见）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _isLoading = null;
    
    /**
     * 启动加载是否尚未完成（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isLoading = null;
    
    /**
     * 是否正在扫描媒体库。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Boolean> _isScanning = null;
    
    /**
     * 是否正在扫描媒体库（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isScanning = null;
    
    public MusicViewModel(@org.jetbrains.annotations.NotNull()
    android.app.Application application) {
        super(null);
    }
    
    /**
     * 全部歌曲（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> getSongs() {
        return null;
    }
    
    /**
     * 按 [searchText] 过滤后的歌曲列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> getFilteredSongs() {
        return null;
    }
    
    /**
     * 收藏的歌曲列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> getFavoriteSongs() {
        return null;
    }
    
    /**
     * 当前播放的歌曲（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.example.musicplayer.data.Song> getCurrentSong() {
        return null;
    }
    
    /**
     * 是否正在播放（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isPlaying() {
        return null;
    }
    
    /**
     * 已收藏歌曲的 ID 集合（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.Set<java.lang.Long>> getFavoriteIds() {
        return null;
    }
    
    /**
     * 最近播放的歌曲列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> getRecentSongs() {
        return null;
    }
    
    /**
     * 搜索框文本（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.String> getSearchText() {
        return null;
    }
    
    /**
     * 已排除目录列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<java.lang.String>> getExcludedFolders() {
        return null;
    }
    
    /**
     * 包含音乐的目录列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<java.lang.String>> getMusicFolders() {
        return null;
    }
    
    /**
     * 待恢复到播放服务的状态（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.example.musicplayer.ui.PendingServiceRestore> getPendingServiceRestore() {
        return null;
    }
    
    /**
     * 是否深色模式（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isDark() {
        return null;
    }
    
    /**
     * 专辑聚合列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.AlbumInfo>> getAlbums() {
        return null;
    }
    
    /**
     * 歌手聚合列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.ArtistInfo>> getArtists() {
        return null;
    }
    
    /**
     * 当前播放队列（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.data.Song>> getQueue() {
        return null;
    }
    
    /**
     * 当前播放进度（毫秒）（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Long> getCurrentPositionMs() {
        return null;
    }
    
    /**
     * 当前歌曲总时长（毫秒）（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Long> getDurationMs() {
        return null;
    }
    
    /**
     * 播放模式（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.example.musicplayer.PlayMode> getPlayMode() {
        return null;
    }
    
    /**
     * 歌单列表（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.musicplayer.Playlist>> getPlaylists() {
        return null;
    }
    
    /**
     * 播放音量（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Float> getVolume() {
        return null;
    }
    
    /**
     * 是否自动播放（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> getAutoPlay() {
        return null;
    }
    
    /**
     * 列表是否显示专辑封面（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> getShowAlbumArt() {
        return null;
    }
    
    /**
     * 列表是否显示歌曲路径（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> getShowPath() {
        return null;
    }
    
    /**
     * 正在播放动画模式（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.String> getPlayingAnimationMode() {
        return null;
    }
    
    /**
     * 是否显示正在播放动画（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> getShowPlayingAnimation() {
        return null;
    }
    
    /**
     * 主题色（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Integer> getThemeColor() {
        return null;
    }
    
    /**
     * 界面语言代码（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.String> getLanguage() {
        return null;
    }
    
    /**
     * 启动加载是否尚未完成（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isLoading() {
        return null;
    }
    
    /**
     * 是否正在扫描媒体库（对外只读）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Boolean> isScanning() {
        return null;
    }
    
    /**
     * 切换界面语言并持久化（Activity 随后重建生效）。
     */
    public final void setLanguage(@org.jetbrains.annotations.NotNull()
    java.lang.String languageCode) {
    }
    
    /**
     * 更新搜索文本，触发 [filteredSongs] 重算。
     */
    public final void setSearchText(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
    }
    
    /**
     * 切换深色 / 浅色模式并持久化。
     */
    public final void toggleTheme() {
    }
    
    /**
     * 设置主题色并持久化。
     */
    public final void setThemeColor(int color) {
    }
    
    /**
     * 设置播放音量并持久化（服务侧由 Activity 同步）。
     */
    public final void setVolume(float value) {
    }
    
    /**
     * 设置是否自动播放并持久化。
     */
    public final void setAutoPlay(boolean value) {
    }
    
    /**
     * 设置列表是否显示专辑封面并持久化。
     */
    public final void setShowAlbumArt(boolean value) {
    }
    
    /**
     * 设置列表是否显示歌曲路径并持久化。
     */
    public final void setShowPath(boolean value) {
    }
    
    /**
     * 设置正在播放动画模式（"gif" / "frame"）并持久化。
     */
    public final void setPlayingAnimationMode(@org.jetbrains.annotations.NotNull()
    java.lang.String value) {
    }
    
    /**
     * 设置是否显示正在播放动画并持久化。
     */
    public final void setShowPlayingAnimation(boolean value) {
    }
    
    /**
     * 设置播放模式并持久化。
     */
    public final void setPlayMode(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.PlayMode mode) {
    }
    
    /**
     * 保存当前歌曲与进度（如退出时调用）。
     *
     * @param song 当前歌曲；为 null 时只保存进度
     */
    public final void saveSongState(@org.jetbrains.annotations.Nullable()
    com.example.musicplayer.data.Song song, long positionMs) {
    }
    
    /**
     * 返回持久化中保存的上次播放状态：[Pair.first] 为歌曲 ID
     * （无记录时 -1），[Pair.second] 为进度（毫秒）。
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlin.Pair<java.lang.Long, java.lang.Long> restorePlaybackState() {
        return null;
    }
    
    /**
     * 扫描完成后调用：把持久化的队列、当前歌曲和进度打包成
     * [PendingServiceRestore]，等 Activity 推给播放服务恢复（不自动播放）。
     */
    private final void restoreSavedPlayback() {
    }
    
    /**
     * 新建一个歌单并持久化。
     */
    public final void createPlaylist(@org.jetbrains.annotations.NotNull()
    java.lang.String name, @org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> songs) {
    }
    
    /**
     * 向指定名称的歌单追加一首歌（歌单不存在则忽略）。
     */
    public final void addSongToPlaylist(@org.jetbrains.annotations.NotNull()
    java.lang.String playlistName, @org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.Song song) {
    }
    
    /**
     * 删除指定名称的歌单并持久化。
     */
    public final void deletePlaylist(@org.jetbrains.annotations.NotNull()
    java.lang.String name) {
    }
    
    /**
     * 返回指定名称歌单的歌曲列表（映射回当前扫描到的歌曲）。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.musicplayer.data.Song> getPlaylistByName(@org.jetbrains.annotations.NotNull()
    java.lang.String name) {
        return null;
    }
    
    /**
     * 返回按当前搜索文本过滤后的歌曲列表（一次性快照，
     * 供点击播放时确定所在列表使用）。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.musicplayer.data.Song> getFilteredSongs() {
        return null;
    }
    
    /**
     * 应用启动时调用（存储权限已授予后）：扫描全盘歌曲并恢复上次的播放状态。
     * 歌曲不再持久化：每次启动都从磁盘重新扫描，保存在内存中供本会话使用。
     */
    public final void initialize() {
    }
    
    /**
     * 用户手动触发的扫描：重新扫描磁盘并替换内存中的歌曲列表。
     */
    public final void refreshSongs() {
    }
    
    /**
     * 提前结束启动加载遮罩（如存储权限被拒绝时）。
     */
    public final void markLoadingFinished() {
    }
    
    /**
     * 执行一次完整扫描：更新歌曲列表与派生数据、刷新收藏 / 最近播放 /
     * 排除目录，并保证加载遮罩至少展示 [MIN_LOADING_MS] 毫秒。
     */
    private final java.lang.Object performScan(kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * 从数据库刷新收藏 ID 集合。
     */
    public final void refreshFavorites() {
    }
    
    /**
     * 从数据库刷新最近播放记录。
     */
    public final void refreshRecent() {
    }
    
    /**
     * 从数据库刷新排除目录列表。
     */
    public final void refreshExcludedFolders() {
    }
    
    /**
     * 新增一个排除目录，然后刷新目录列表并重新扫描。
     */
    public final void addExcludedFolder(@org.jetbrains.annotations.NotNull()
    java.lang.String path) {
    }
    
    /**
     * 移除一个排除目录（重新纳入扫描），然后刷新并重新扫描。
     */
    public final void removeExcludedFolder(@org.jetbrains.annotations.NotNull()
    java.lang.String path) {
    }
    
    /**
     * 收藏 / 取消收藏指定歌曲，然后刷新收藏集合。
     */
    public final void toggleFavorite(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.Song song) {
    }
    
    /**
     * 清空所有收藏，然后刷新收藏集合。
     */
    public final void clearFavorites() {
    }
    
    /**
     * 记录一次最近播放，然后刷新最近播放列表。
     */
    public final void markRecentPlay(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.Song song) {
    }
    
    /**
     * 更新当前播放歌曲（由 Activity 在切歌时同步）。
     */
    public final void setCurrentSong(@org.jetbrains.annotations.Nullable()
    com.example.musicplayer.data.Song song) {
    }
    
    /**
     * 更新播放状态（由 Activity 轮询同步）。
     */
    public final void setIsPlaying(boolean isPlaying) {
    }
    
    /**
     * 更新 UI 侧的播放队列副本。
     */
    public final void setQueue(@org.jetbrains.annotations.NotNull()
    java.util.List<com.example.musicplayer.data.Song> queue) {
    }
    
    /**
     * 在队列内把歌曲从 [fromIndex] 移动到 [toIndex]（越界忽略）。
     */
    public final void reorderQueue(int fromIndex, int toIndex) {
    }
    
    /**
     * 按标题排序队列。
     */
    public final void sortQueueByTitle() {
    }
    
    /**
     * 从队列中移除指定 ID 的歌曲（全部副本）。
     */
    public final void removeSongFromQueue(long songId) {
    }
    
    /**
     * 更新播放进度与总时长（由 Activity 轮询同步）。
     */
    public final void setProgress(long positionMs, long durationMs) {
    }
    
    /**
     * 暴露封面管理器给 UI（提取封面 / 缓存位图）。
     */
    @org.jetbrains.annotations.NotNull()
    public final com.example.musicplayer.AlbumArtManager getAlbumArtManager() {
        return null;
    }
    
    /**
     * 从歌曲列表派生聚合数据：专辑列表、歌手列表和包含音乐的目录列表，
     * 全部使用中文 Collator 排序。
     */
    private final java.lang.Object updateDerived(java.util.List<com.example.musicplayer.data.Song> list, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}