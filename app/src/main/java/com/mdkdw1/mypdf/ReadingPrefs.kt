package com.mdkdw1.mypdf

import android.content.Context

class ReadingPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("reading_prefs", Context.MODE_PRIVATE)

    // ── 파일별 마지막 페이지 ──
    fun savePage(fileName: String, page: Int) {
        prefs.edit().putInt("page_$fileName", page).apply()
    }

    fun getPage(fileName: String): Int = prefs.getInt("page_$fileName", 0)

    // ── v1.011: 파일별 전체 페이지 수(목록의 읽기 진행률 표시용) ──
    fun savePageCount(fileName: String, count: Int) {
        prefs.edit().putInt("pages_$fileName", count).apply()
    }

    fun getPageCount(fileName: String): Int = prefs.getInt("pages_$fileName", 0)

    // ── 최근 본 시각 ──
    fun saveLastOpened(fileName: String) {
        prefs.edit().putLong("last_$fileName", System.currentTimeMillis()).apply()
    }

    fun getLastOpened(fileName: String): Long = prefs.getLong("last_$fileName", 0L)

    // ── 즐겨찾기 ──
    fun toggleFavorite(fileName: String): Boolean {
        val current = isFavorite(fileName)
        prefs.edit().putBoolean("fav_$fileName", !current).apply()
        return !current
    }

    fun isFavorite(fileName: String): Boolean = prefs.getBoolean("fav_$fileName", false)

    fun getFavorites(): Set<String> {
        return prefs.all.filter { it.key.startsWith("fav_") && it.value == true }
            .keys.map { it.removePrefix("fav_") }.toSet()
    }

    // ── v1.012: 파일별 책갈피(1-기반 페이지 번호, "3,7,12") ──
    fun getBookmarks(fileName: String): String = prefs.getString("marks_$fileName", "") ?: ""

    fun setBookmarks(fileName: String, raw: String) {
        prefs.edit().putString("marks_$fileName", raw).apply()
    }

    /** 파일을 지우면 그 파일의 페이지·책갈피·즐겨찾기 기록도 함께 지운다. */
    fun clearFile(fileName: String) {
        prefs.edit().apply {
            remove("page_$fileName")
            remove("pages_$fileName")
            remove("last_$fileName")
            remove("fav_$fileName")
            remove("marks_$fileName")
        }.apply()
    }

    // ── 전역 설정 ──
    /** 파일 목록 정렬 방식(0=최근 본, 1=이름, 2=즐겨찾기). 앱을 다시 열어도 유지. */
    var sortMode: Int
        get() = prefs.getInt("sort_mode", 0).let { if (it in 0..2) it else 0 }
        set(v) = prefs.edit().putInt("sort_mode", v).apply()

    var darkMode: Boolean
        get() = prefs.getBoolean("dark_mode", false)
        set(v) = prefs.edit().putBoolean("dark_mode", v).apply()

    var ebookMode: Boolean
        get() = prefs.getBoolean("ebook_mode", true)
        set(v) = prefs.edit().putBoolean("ebook_mode", v).apply()

    var keepScreenOn: Boolean
        get() = prefs.getBoolean("keep_screen_on", true)
        set(v) = prefs.edit().putBoolean("keep_screen_on", v).apply()

    var volumeKeyPage: Boolean
        get() = prefs.getBoolean("volume_key_page", true)
        set(v) = prefs.edit().putBoolean("volume_key_page", v).apply()
}
