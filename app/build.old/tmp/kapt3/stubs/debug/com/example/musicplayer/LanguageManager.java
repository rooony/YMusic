package com.example.musicplayer;

/**
 * 应用内语言管理：读取设置中保存的语言并应用到 [context] 的资源配置。
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\n\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\f"}, d2 = {"Lcom/example/musicplayer/LanguageManager;", "", "()V", "LANG_EN", "", "LANG_ZH", "apply", "", "context", "Landroid/content/Context;", "getDisplayLanguage", "language", "app_debug"})
public final class LanguageManager {
    
    /**
     * 中文语言代码。
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String LANG_ZH = "zh";
    
    /**
     * 英文语言代码。
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String LANG_EN = "en";
    @org.jetbrains.annotations.NotNull()
    public static final com.example.musicplayer.LanguageManager INSTANCE = null;
    
    private LanguageManager() {
        super();
    }
    
    /**
     * 根据设置中的语言选项更新 [context] 的 Locale 配置，
     * 需在 Activity 的 super.onCreate 之前调用。
     */
    public final void apply(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    /**
     * 返回语言代码对应的显示名称（用于设置界面按钮）。
     */
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getDisplayLanguage(@org.jetbrains.annotations.NotNull()
    java.lang.String language) {
        return null;
    }
}