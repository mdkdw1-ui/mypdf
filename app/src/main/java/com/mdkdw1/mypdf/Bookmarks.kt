package com.mdkdw1.mypdf

/**
 * v1.012: 책갈피(페이지 표시) 순수 로직. 저장 형식은 "3,7,12" (1-기반 페이지 번호, 오름차순).
 * Android 클래스에 의존하지 않아 JVM 단위 테스트로 검증한다.
 */
object Bookmarks {

    /** 저장된 문자열을 1-기반 페이지 번호 목록으로. 잘못된 값·중복·0 이하는 버리고 오름차순으로 정렬. */
    fun parse(raw: String?): List<Int> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it >= 1 }
            .distinct()
            .sorted()
    }

    /** 페이지 번호 목록을 저장 문자열로. */
    fun encode(pages: List<Int>): String = pages.filter { it >= 1 }.distinct().sorted().joinToString(",")

    /**
     * 책갈피 추가/해제. 돌려주는 값: (새 저장 문자열, 이번에 추가됐는지 여부).
     * page 는 1-기반.
     */
    fun toggle(raw: String?, page: Int): Pair<String, Boolean> {
        if (page < 1) return (encode(parse(raw))) to false
        val pages = parse(raw).toMutableList()
        val added = if (pages.contains(page)) {
            pages.remove(page); false
        } else {
            pages.add(page); true
        }
        return encode(pages) to added
    }

    /** 해당 페이지가 책갈피에 있는지. */
    fun contains(raw: String?, page: Int): Boolean = parse(raw).contains(page)

    /** 파일 메뉴에 보여 줄 짧은 목록: "3쪽 · 12쪽 · 30쪽" (많으면 "3쪽 외 4"). */
    fun shortList(raw: String?, maxShown: Int = 3): String {
        val pages = parse(raw)
        if (pages.isEmpty()) return ""
        if (pages.size <= maxShown) return pages.joinToString(" · ") { "${it}쪽" }
        return pages.take(maxShown).joinToString(" · ") { "${it}쪽" } + " 외 ${pages.size - maxShown}"
    }

    /** 책갈피 목록 항목 문구: "12쪽 · 전체 120쪽 중 10%" (전체 쪽수를 모르면 "12쪽"). */
    fun itemLabel(page: Int, pageCount: Int): String =
        if (pageCount > 0) "${page}쪽 · 전체 ${pageCount}쪽 중 ${ProgressFormat.percent(page - 1, pageCount)}%"
        else "${page}쪽"
}
