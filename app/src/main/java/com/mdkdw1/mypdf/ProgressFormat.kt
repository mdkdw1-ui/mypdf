package com.mdkdw1.mypdf

import java.util.Locale
import kotlin.math.roundToInt

/**
 * v1.011: 읽기 진행·파일 목록 표시 문자열 순수 로직(Android 클래스 의존 없음 → JVM 단위 테스트).
 */
object ProgressFormat {

    /** 뷰어 하단 페이지 표시: "3 / 120 · 3%". pageCount 가 0 이면 "0 / 0". */
    fun pageInfo(currentPageZeroBased: Int, pageCount: Int): String {
        if (pageCount <= 0) return "0 / 0"
        val page = (currentPageZeroBased + 1).coerceIn(1, pageCount)
        val pct = (page * 100.0 / pageCount).roundToInt().coerceIn(0, 100)
        return "$page / $pageCount · $pct%"
    }

    /** 읽기 진행률(0~100). 아직 연 적이 없으면(pageCount 0) -1. */
    fun percent(lastPageZeroBased: Int, pageCount: Int): Int {
        if (pageCount <= 0) return -1
        val page = (lastPageZeroBased + 1).coerceIn(1, pageCount)
        return (page * 100.0 / pageCount).roundToInt().coerceIn(0, 100)
    }

    /** 파일 크기: 1.2 MB / 512 KB / 900 B. */
    fun sizeText(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return if (kb < 1.0) "$bytes B" else String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        return String.format(Locale.US, "%.2f GB", mb / 1024.0)
    }

    /** 마지막 열람 시각: 방금 전 / N분 전 / N시간 전 / N일 전 / N개월 전, 기록 없으면 "". */
    fun relativeSeen(nowMs: Long, thenMs: Long): String {
        if (thenMs <= 0L || nowMs <= thenMs) return if (thenMs <= 0L) "" else "방금 전"
        val min = (nowMs - thenMs) / 60_000L
        return when {
            min < 1L -> "방금 전"
            min < 60L -> "${min}분 전"
            min < 60L * 24L -> "${min / 60L}시간 전"
            min < 60L * 24L * 30L -> "${min / (60L * 24L)}일 전"
            else -> "${min / (60L * 24L * 30L)}개월 전"
        }
    }

    /**
     * 파일 목록 한 줄 요약: "1.2 MB · 12/340쪽 (3%) · 최근 2일 전 · 🔖 2".
     * 아직 안 열어 본 파일은 크기와 "아직 안 봄"만 보여 준다.
     * 책갈피가 있으면(markCount > 0) 끝에 "🔖 N"을 붙인다.
     */
    fun listSubtitle(
        sizeBytes: Long,
        lastPageZeroBased: Int,
        pageCount: Int,
        nowMs: Long,
        lastOpenedMs: Long,
        markCount: Int = 0
    ): String {
        val parts = mutableListOf<String>()
        parts.add(sizeText(sizeBytes))
        if (pageCount > 0) {
            val page = (lastPageZeroBased + 1).coerceIn(1, pageCount)
            parts.add("$page/${pageCount}쪽 (${percent(lastPageZeroBased, pageCount)}%)")
        }
        val seen = relativeSeen(nowMs, lastOpenedMs)
        parts.add(if (seen.isEmpty()) "아직 안 봄" else "최근 $seen")
        if (markCount > 0) parts.add("🔖 $markCount")
        return parts.joinToString(" · ")
    }

    /**
     * v1.012: 같은 이름의 PDF를 다시 넣을 때 덮어쓰지 않고 "이름 (2).pdf" 처럼 비어 있는 이름을 고른다.
     * existing 은 이미 저장된 파일 이름 목록(대소문자 구분 없이 비교).
     */
    fun uniqueFileName(name: String, existing: Collection<String>): String {
        val taken = existing.map { it.lowercase() }.toSet()
        if (name.lowercase() !in taken) return name
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var n = 2
        while (true) {
            val candidate = "$base ($n)$ext"
            if (candidate.lowercase() !in taken) return candidate
            n++
        }
    }

    /** 페이지 이동 다이얼로그 검증: 1~pageCount 사이면 0-기반 인덱스, 아니면 null. */
    fun parsePageInput(text: String?, pageCount: Int): Int? {
        if (pageCount <= 0) return null
        val n = text?.trim()?.toIntOrNull() ?: return null
        return if (n in 1..pageCount) n - 1 else null
    }
}
