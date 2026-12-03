package com.example.musicplayer

import android.net.Uri

/**
 * 将 [Uri] 转为字符串形式（即 `toString()` 的语义化封装），
 * 便于以 String 持久化或传递。
 */
fun Uri.toAndroidUriString(): String = this.toString()
