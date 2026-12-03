package com.example.musicplayer

import android.content.Context
import java.util.Locale

/**
 * 应用内语言管理：读取设置中保存的语言并应用到 [context] 的资源配置。
 */
object LanguageManager {
    /** 中文语言代码。 */
    const val LANG_ZH = "zh"

    /** 英文语言代码。 */
    const val LANG_EN = "en"

    /**
     * 根据设置中的语言选项更新 [context] 的 Locale 配置，
     * 需在 Activity 的 super.onCreate 之前调用。
     */
    fun apply(context: Context) {
        val settings = SettingsManager(context)
        val lang = settings.getLanguage()
        val locale = Locale(lang)
        val config = context.resources.configuration
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    /**
     * 返回语言代码对应的显示名称（用于设置界面按钮）。
     */
    fun getDisplayLanguage(language: String): String {
        return when (language) {
            LANG_ZH -> "中文"
            LANG_EN -> "English"
            else -> "中文"
        }
    }
}
