package com.mdkdw1.mypdf

import android.graphics.ColorMatrix
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView
import com.github.barteksc.pdfviewer.listener.OnPageChangeListener
import com.github.barteksc.pdfviewer.listener.OnLoadCompleteListener
import com.github.barteksc.pdfviewer.scroll.DefaultScrollHandle
import java.io.File

class ReaderActivity : AppCompatActivity(), OnPageChangeListener, OnLoadCompleteListener {

    private lateinit var pdfView: PDFView
    private lateinit var toolbar: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var tvPageInfo: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var btnDark: Button
    private lateinit var btnToc: Button
    private lateinit var btnSearch: Button
    private lateinit var btnFav: Button
    private lateinit var btnEbook: Button
    private lateinit var btnClose: Button
    private lateinit var btnPrev: Button
    private lateinit var btnNext: Button
    private lateinit var btnMark: Button

    private lateinit var prefs: ReadingPrefs
    private lateinit var pdfFile: File
    private var pageCount = 0
    private var currentPage = 0
    private var toolbarVisible = true
    private var isHorizontal = false

    companion object {
        const val EXTRA_PATH = "pdf_path"
        const val EXTRA_EBOOK = "ebook_mode"

        /** v1.012: 목록에서 책갈피를 눌러 열 때 그 페이지(1-기반)에서 시작. */
        const val EXTRA_START_PAGE = "start_page"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        val path = intent.getStringExtra(EXTRA_PATH)
        if (path == null) {
            Toast.makeText(this, "파일 경로 없음", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        pdfFile = File(path)
        if (!pdfFile.exists()) {
            Toast.makeText(this, "파일 없음: $path", Toast.LENGTH_SHORT).show()
            finish(); return
        }

        prefs = ReadingPrefs(this)
        // 파일 목록의 "이북 모드로 열기" 에서 넘어오면 가로 넘김(이북)으로 시작
        isHorizontal = intent.getBooleanExtra(EXTRA_EBOOK, false)

        pdfView = findViewById(R.id.pdfView)
        toolbar = findViewById(R.id.toolbar)
        bottomBar = findViewById(R.id.bottomBar)
        tvPageInfo = findViewById(R.id.tvPageInfo)
        seekBar = findViewById(R.id.seekBar)
        btnDark = findViewById(R.id.btnDark)
        btnToc = findViewById(R.id.btnToc)
        btnSearch = findViewById(R.id.btnSearch)
        btnFav = findViewById(R.id.btnFav)
        btnEbook = findViewById(R.id.btnEbook)
        btnClose = findViewById(R.id.btnClose)
        btnPrev = findViewById(R.id.btnPrev)
        btnNext = findViewById(R.id.btnNext)
        btnMark = findViewById(R.id.btnMark)

        if (prefs.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        updateFavButton()

        btnPrev.setOnClickListener { jump(currentPage - 1) }
        btnNext.setOnClickListener { jump(currentPage + 1) }
        btnMark.setOnClickListener { toggleBookmark() }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (fromUser) jump(p)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnDark.setOnClickListener {
            prefs.darkMode = !prefs.darkMode
            applyDarkMode()
        }

        btnEbook.setOnClickListener {
            isHorizontal = !isHorizontal
            prefs.ebookMode = isHorizontal
            Toast.makeText(
                this,
                if (isHorizontal) "가로 넘김 (이북)" else "세로 스크롤",
                Toast.LENGTH_SHORT
            ).show()
            loadPdf()
        }

        // v1.012: ☰ 는 책갈피 목록(이 라이브러리는 목차 미지원) — 책갈피로 이동·삭제, 페이지 번호 이동
        btnToc.setOnClickListener {
            val raw = prefs.getBookmarks(pdfFile.name)
            val pages = Bookmarks.parse(raw)
            val labels = pages.map { Bookmarks.itemLabel(it, pageCount) } + "⌕ 페이지 번호로 이동…"
            val builder = AlertDialog.Builder(this)
                .setTitle("🔖 책갈피")
                .setItems(labels.toTypedArray()) { _, which ->
                    if (which < pages.size) {
                        jump(pages[which] - 1)
                    } else {
                        showSearchDialog()
                    }
                }
            if (pages.isNotEmpty()) {
                builder.setNeutralButton("책갈피 모두 지우기") { _, _ ->
                    prefs.setBookmarks(pdfFile.name, "")
                    updateMarkButton()
                    Toast.makeText(this, "책갈피를 모두 지웠습니다", Toast.LENGTH_SHORT).show()
                }
            } else {
                builder.setMessage("아직 책갈피가 없습니다.\n아래 🔖 버튼을 누르면 지금 보고 있는 페이지를 저장합니다.")
            }
            builder.setNegativeButton("닫기", null).show()
        }

        btnSearch.setOnClickListener { showSearchDialog() }

        btnFav.setOnClickListener {
            prefs.toggleFavorite(pdfFile.name)
            updateFavButton()
            Toast.makeText(
                this,
                if (prefs.isFavorite(pdfFile.name)) "즐겨찾기 추가" else "즐겨찾기 해제",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnClose.setOnClickListener { finish() }
        pdfView.setOnClickListener { toggleToolbar() }

        loadPdf()
    }

    private fun updateFavButton() {
        btnFav.text = if (prefs.isFavorite(pdfFile.name)) "★" else "☆"
    }

    /** v1.012: 지금 페이지가 책갈피에 있으면 진하게, 없으면 흐리게. */
    private fun updateMarkButton() {
        val marked = Bookmarks.contains(prefs.getBookmarks(pdfFile.name), currentPage + 1)
        btnMark.alpha = if (marked) 1f else 0.4f
    }

    private fun toggleBookmark() {
        if (pageCount <= 0) {
            Toast.makeText(this, "페이지를 불러오는 중입니다", Toast.LENGTH_SHORT).show()
            return
        }
        val page = currentPage + 1
        val (newRaw, added) = Bookmarks.toggle(prefs.getBookmarks(pdfFile.name), page)
        prefs.setBookmarks(pdfFile.name, newRaw)
        updateMarkButton()
        Toast.makeText(
            this,
            if (added) "책갈피 저장 · ${page}쪽" else "책갈피 해제 · ${page}쪽",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun toggleToolbar() {
        toolbarVisible = !toolbarVisible
        val v = if (toolbarVisible) View.VISIBLE else View.GONE
        toolbar.visibility = v
        bottomBar.visibility = v
    }

    private fun loadPdf() {
        // v1.012: 목록에서 책갈피를 눌러 왔으면 그 페이지부터, 아니면 마지막으로 보던 페이지부터
        val startPage = intent.getIntExtra(EXTRA_START_PAGE, -1)
        val savedPage = if (startPage >= 1) startPage - 1 else prefs.getPage(pdfFile.name)
        intent.removeExtra(EXTRA_START_PAGE)
        prefs.saveLastOpened(pdfFile.name)

        pdfView.fromFile(pdfFile)
            .enableSwipe(true)
            .swipeHorizontal(isHorizontal)
            .enableDoubletap(true)
            .enableAntialiasing(true)
            .spacing(if (isHorizontal) 0 else 10)
            .defaultPage(savedPage)
            .scrollHandle(DefaultScrollHandle(this))
            .onLoad(this)
            .onPageChange(this)
            .load()

        applyDarkMode()
    }

    private fun applyDarkMode() {
        // 배경색만 변경 (setColorMatrix 미지원)
        if (prefs.darkMode) {
            window.decorView.setBackgroundColor(0xFF000000.toInt())
            pdfView.setBackgroundColor(0xFF000000.toInt())
            btnDark.text = "☀"
        } else {
            window.decorView.setBackgroundColor(0xFFEEEEEE.toInt())
            pdfView.setBackgroundColor(0xFFEEEEEE.toInt())
            btnDark.text = "🌙"
        }
    }

    private fun jump(page: Int) {
        if (page in 0 until pageCount) {
            pdfView.jumpTo(page)
        }
    }

    override fun loadComplete(nbPages: Int) {
        pageCount = nbPages
        prefs.savePageCount(pdfFile.name, nbPages)
        runOnUiThread {
            seekBar.max = (nbPages - 1).coerceAtLeast(0)
            tvPageInfo.text = ProgressFormat.pageInfo(currentPage.coerceIn(0, (nbPages - 1).coerceAtLeast(0)), nbPages)
            updateMarkButton()
        }
    }

    override fun onPageChanged(page: Int, pageCount: Int) {
        currentPage = page
        prefs.savePage(pdfFile.name, page)
        runOnUiThread {
            tvPageInfo.text = ProgressFormat.pageInfo(page, pageCount)
            seekBar.progress = page
            updateMarkButton()
        }
    }

    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "페이지 번호"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(this)
            .setTitle("페이지 이동")
            .setMessage("1 ~ $pageCount 사이 숫자 입력")
            .setView(input)
            .setPositiveButton("이동") { _, _ ->
                val target = ProgressFormat.parsePageInput(input.text.toString(), pageCount)
                if (target != null) {
                    jump(target)
                } else {
                    Toast.makeText(this, "1~$pageCount 사이 숫자", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("취소", null)
            .show()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (prefs.volumeKeyPage) {
            when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_DOWN -> { jump(currentPage + 1); return true }
                KeyEvent.KEYCODE_VOLUME_UP -> { jump(currentPage - 1); return true }
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
