package com.mdkdw1.mypdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.012: 책갈피 순수 로직 테스트. */
class BookmarksTest {

    @Test
    fun parseIgnoresGarbageAndSortsUnique() {
        assertEquals(listOf(3, 7, 12), Bookmarks.parse("12, 3, 7, 3"))
        assertEquals(emptyList<Int>(), Bookmarks.parse(""))
        assertEquals(emptyList<Int>(), Bookmarks.parse(null))
        assertEquals(listOf(1), Bookmarks.parse("0,1,-4,abc,2.5"))
        assertEquals("3,7,12", Bookmarks.encode(listOf(12, 3, 7, 3)))
    }

    @Test
    fun toggleAddsAndRemoves() {
        val (raw1, added1) = Bookmarks.toggle("", 5)
        assertTrue(added1)
        assertEquals("5", raw1)
        val (raw2, added2) = Bookmarks.toggle(raw1, 2)
        assertTrue(added2)
        assertEquals("2,5", raw2)
        val (raw3, added3) = Bookmarks.toggle(raw2, 5)
        assertFalse(added3)
        assertEquals("2", raw3)
        // 1 미만 페이지는 무시
        val (raw4, added4) = Bookmarks.toggle(raw3, 0)
        assertFalse(added4)
        assertEquals("2", raw4)
    }

    @Test
    fun containsChecksOneBasedPage() {
        assertTrue(Bookmarks.contains("2,5", 5))
        assertFalse(Bookmarks.contains("2,5", 4))
        assertFalse(Bookmarks.contains("", 1))
    }

    @Test
    fun shortListSummarisesPages() {
        assertEquals("", Bookmarks.shortList(""))
        assertEquals("3쪽 · 12쪽", Bookmarks.shortList("3,12"))
        assertEquals("2쪽 · 3쪽 · 4쪽 외 2", Bookmarks.shortList("2,3,4,8,9"))
        assertEquals("2쪽 · 3쪽 외 2", Bookmarks.shortList("2,3,4,8", maxShown = 2))
    }

    @Test
    fun itemLabelShowsPercentWhenPageCountKnown() {
        assertEquals("12쪽 · 전체 120쪽 중 10%", Bookmarks.itemLabel(12, 120))
        assertEquals("1쪽 · 전체 4쪽 중 25%", Bookmarks.itemLabel(1, 4))
        assertEquals("12쪽", Bookmarks.itemLabel(12, 0))
    }
}
