package com.mdkdw1.mypdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** v1.011: 읽기 진행·파일 목록 표시 문자열 테스트. */
class ProgressFormatTest {

    @Test
    fun pageInfoShowsPageAndPercent() {
        assertEquals("1 / 100 · 1%", ProgressFormat.pageInfo(0, 100))
        assertEquals("50 / 100 · 50%", ProgressFormat.pageInfo(49, 100))
        assertEquals("120 / 120 · 100%", ProgressFormat.pageInfo(119, 120))
        assertEquals("0 / 0", ProgressFormat.pageInfo(0, 0))
        assertEquals("0 / 0", ProgressFormat.pageInfo(3, -1))
    }

    @Test
    fun pageInfoClampsOutOfRangePage() {
        assertEquals("10 / 10 · 100%", ProgressFormat.pageInfo(99, 10))
        assertEquals("1 / 10 · 10%", ProgressFormat.pageInfo(-5, 10))
    }

    @Test
    fun percentIsMinusOneWhenNeverOpened() {
        assertEquals(-1, ProgressFormat.percent(0, 0))
        assertEquals(0, ProgressFormat.percent(0, 1000))
        assertEquals(100, ProgressFormat.percent(9, 10))
    }

    @Test
    fun sizeTextFormatsBytesKbMbGb() {
        assertEquals("0 B", ProgressFormat.sizeText(0))
        assertEquals("512 B", ProgressFormat.sizeText(512))
        assertEquals("1 KB", ProgressFormat.sizeText(1024))
        assertEquals("500 KB", ProgressFormat.sizeText(512_000))
        assertEquals("1.2 MB", ProgressFormat.sizeText(1_258_291))
        assertEquals("2.00 GB", ProgressFormat.sizeText(2L * 1024 * 1024 * 1024))
    }

    @Test
    fun relativeSeenBuckets() {
        val now = 10_000_000_000L
        assertEquals("", ProgressFormat.relativeSeen(now, 0L))
        assertEquals("방금 전", ProgressFormat.relativeSeen(now, now - 20_000L))
        assertEquals("5분 전", ProgressFormat.relativeSeen(now, now - 5 * 60_000L))
        assertEquals("2시간 전", ProgressFormat.relativeSeen(now, now - 2 * 3_600_000L))
        assertEquals("3일 전", ProgressFormat.relativeSeen(now, now - 3 * 86_400_000L))
        assertEquals("2개월 전", ProgressFormat.relativeSeen(now, now - 61L * 86_400_000L))
        // 시계가 미래로 돌아가도 예외 없이 방금 전
        assertEquals("방금 전", ProgressFormat.relativeSeen(now, now + 5_000L))
    }

    @Test
    fun listSubtitleUnopenedAndInProgress() {
        val now = 1_700_000_000_000L
        assertEquals("2.0 MB · 3/10쪽 (30%) · 최근 1일 전",
            ProgressFormat.listSubtitle(2_097_152L, 2, 10, now, now - 86_400_000L))
        assertEquals("500 KB · 아직 안 봄",
            ProgressFormat.listSubtitle(512_000L, 0, 0, now, 0L))
        assertEquals("1.2 MB · 1/5쪽 (20%) · 최근 방금 전",
            ProgressFormat.listSubtitle(1_258_291L, 0, 5, now, now - 1_000L))
    }

    @Test
    fun listSubtitleAppendsBookmarkCountWhenPresent() {
        val now = 1_700_000_000_000L
        assertEquals("2.0 MB · 3/10쪽 (30%) · 최근 1일 전 · 🔖 2",
            ProgressFormat.listSubtitle(2_097_152L, 2, 10, now, now - 86_400_000L, markCount = 2))
        // 책갈피가 없으면 기존 문구 그대로
        assertEquals("2.0 MB · 3/10쪽 (30%) · 최근 1일 전",
            ProgressFormat.listSubtitle(2_097_152L, 2, 10, now, now - 86_400_000L, markCount = 0))
    }

    @Test
    fun uniqueFileNameAvoidsOverwrite() {
        assertEquals("book.pdf", ProgressFormat.uniqueFileName("book.pdf", listOf("other.pdf")))
        assertEquals("book (2).pdf", ProgressFormat.uniqueFileName("book.pdf", listOf("book.pdf")))
        assertEquals("book (3).pdf", ProgressFormat.uniqueFileName("book.pdf", listOf("BOOK.pdf", "book (2).pdf")))
        assertEquals("notes (2)", ProgressFormat.uniqueFileName("notes", listOf("notes")))
        assertEquals("a.b (2).pdf", ProgressFormat.uniqueFileName("a.b.pdf", listOf("a.b.pdf")))
    }

    @Test
    fun parsePageInputValidatesRange() {
        assertEquals(0, ProgressFormat.parsePageInput("1", 10))
        assertEquals(9, ProgressFormat.parsePageInput(" 10 ", 10))
        assertNull(ProgressFormat.parsePageInput("0", 10))
        assertNull(ProgressFormat.parsePageInput("11", 10))
        assertNull(ProgressFormat.parsePageInput("abc", 10))
        assertNull(ProgressFormat.parsePageInput(null, 10))
        assertNull(ProgressFormat.parsePageInput("1", 0))
    }
}
