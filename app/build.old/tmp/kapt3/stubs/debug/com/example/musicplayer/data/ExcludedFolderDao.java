package com.example.musicplayer.data;

/**
 * 已排除目录表的 Room 数据访问接口。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\bg\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\n\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\fH\u00a7@\u00a2\u0006\u0002\u0010\r\u00a8\u0006\u000e"}, d2 = {"Lcom/example/musicplayer/data/ExcludedFolderDao;", "", "addFolder", "", "folder", "Lcom/example/musicplayer/data/ExcludedFolder;", "(Lcom/example/musicplayer/data/ExcludedFolder;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getFolders", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "removeFolder", "path", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
@androidx.room.Dao()
public abstract interface ExcludedFolderDao {
    
    /**
     * 新增一个排除目录；若已存在则替换。
     */
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object addFolder(@org.jetbrains.annotations.NotNull()
    com.example.musicplayer.data.ExcludedFolder folder, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * 移除指定路径的排除目录（重新纳入扫描）。
     */
    @androidx.room.Query(value = "DELETE FROM excluded_folders WHERE path = :path")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object removeFolder(@org.jetbrains.annotations.NotNull()
    java.lang.String path, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * 返回所有排除目录，按路径升序排列。
     */
    @androidx.room.Query(value = "SELECT * FROM excluded_folders ORDER BY path ASC")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getFolders(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.example.musicplayer.data.ExcludedFolder>> $completion);
}