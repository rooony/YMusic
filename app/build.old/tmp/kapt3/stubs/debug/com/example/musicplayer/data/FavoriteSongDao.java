package com.example.musicplayer.data;

/**
 * 收藏表的 Room 数据访问接口。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\bg\u0018\u00002\u00020\u0001J\u000e\u0010\u0002\u001a\u00020\u0003H\u00a7@\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H\u00a7@\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\b\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nH\u00a7@\u00a2\u0006\u0002\u0010\u000bJ\u0016\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0007H\u00a7@\u00a2\u0006\u0002\u0010\u000fJ\u0016\u0010\u0010\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u0007H\u00a7@\u00a2\u0006\u0002\u0010\u000f\u00a8\u0006\u0011"}, d2 = {"Lcom/example/musicplayer/data/FavoriteSongDao;", "", "clearFavorites", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getFavoriteIds", "", "", "insertFavorite", "song", "Lcom/example/musicplayer/data/FavoriteSong;", "(Lcom/example/musicplayer/data/FavoriteSong;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "isFavorite", "", "songId", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "removeFavorite", "app_debug"})
@androidx.room.Dao()
public abstract interface FavoriteSongDao {
    
    /**
     * 收藏一首歌；若已收藏则忽略（不做任何修改）。
     */
    @androidx.room.Insert(onConflict = 5)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object insertFavorite(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.FavoriteSong song, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * 取消收藏指定 ID 的歌曲。
     */
    @androidx.room.Query(value = "DELETE FROM favorite_songs WHERE songId = :songId")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object removeFavorite(long songId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * 清空所有收藏。
     */
    @androidx.room.Query(value = "DELETE FROM favorite_songs")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object clearFavorites(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * 返回所有已收藏的歌曲 ID 列表。
     */
    @androidx.room.Query(value = "SELECT songId FROM favorite_songs")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getFavoriteIds(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<java.lang.Long>> $completion);
    
    /**
     * 判断指定歌曲是否已收藏。
     */
    @androidx.room.Query(value = "SELECT EXISTS(SELECT 1 FROM favorite_songs WHERE songId = :songId)")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object isFavorite(long songId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion);
}