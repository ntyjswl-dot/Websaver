package com.example.websaver

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.graphics.Color
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var urlInput: EditText
    private lateinit var status: TextView
    private lateinit var savedList: LinearLayout
    private lateinit var archiveDir: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        archiveDir = File(getExternalFilesDir(null), "saved_pages")
        if (!archiveDir.exists()) archiveDir.mkdirs()
        buildScreen()
        configureWebView()
        refreshSavedPages()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 12)
            setBackgroundColor(Color.rgb(248, 249, 252))
        }

        val heading = TextView(this).apply {
            text = "WebSaver"
            textSize = 26f
            setTextColor(Color.rgb(25, 45, 75))
            setPadding(0, 4, 0, 12)
        }
        root.addView(heading)

        urlInput = EditText(this).apply {
            hint = "Website URL (https://example.com)"
            textSize = 15f
            singleLine = true
            setPadding(12, 8, 12, 8)
        }
        root.addView(urlInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val openButton = Button(this).apply {
            text = "Open page"
            setOnClickListener { openEnteredUrl() }
        }
        val saveButton = Button(this).apply {
            text = "Save offline"
            setOnClickListener { saveCurrentPage() }
        }
        buttons.addView(openButton, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        buttons.addView(saveButton, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(buttons)

        status = TextView(this).apply {
            text = "Enter a URL, open it, then tap Save offline."
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, 6, 0, 8)
        }
        root.addView(status)

        webView = WebView(this)
        root.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val savedHeading = TextView(this).apply {
            text = "Saved pages"
            textSize = 18f
            setTextColor(Color.rgb(25, 45, 75))
            setPadding(0, 10, 0, 4)
        }
        root.addView(savedHeading)

        val scroll = ScrollView(this)
        savedList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(savedList)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 150
        ))

        setContentView(root)
    }

    private fun configureWebView() {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                status.text = "Loading page…"
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                status.text = "Page loaded: ${url ?: ""}"
            }
        }
    }

    private fun normalizedUrl(raw: String): String? {
        val value = raw.trim()
        if (value.isEmpty()) return null
        val withScheme = if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
        return if (android.util.Patterns.WEB_URL.matcher(withScheme).matches()) withScheme else null
    }

    private fun openEnteredUrl() {
        val url = normalizedUrl(urlInput.text.toString())
        if (url == null) {
            status.text = "Please enter a valid website URL."
            return
        }
        urlInput.setText(url)
        webView.visibility = View.VISIBLE
        webView.loadUrl(url)
    }

    private fun saveCurrentPage() {
        val current = webView.url
        if (current.isNullOrBlank() || !(current.startsWith("http://") || current.startsWith("https://"))) {
            status.text = "First open a webpage, then save it."
            return
        }
        status.text = "Saving webpage archive… Keep the page open."
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeHost = try { android.net.Uri.parse(current).host?.replace(Regex("[^A-Za-z0-9.-]"), "_") ?: "page" } catch (_: Exception) { "page" }
        val target = File(archiveDir, "${safeHost}_$stamp.mht")
        webView.saveWebArchive(target.absolutePath, false) { path ->
            runOnUiThread {
                if (path != null && File(path).exists() && File(path).length() > 0) {
                    status.text = "Saved offline: ${File(path).name}"
                    refreshSavedPages()
                } else {
                    status.text = "Could not save this page. Some sites block complete archiving."
                }
            }
        }
    }

    private fun refreshSavedPages() {
        savedList.removeAllViews()
        val files = archiveDir.listFiles()
            ?.filter { it.isFile && it.extension.equals("mht", true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()

        if (files.isEmpty()) {
            savedList.addView(TextView(this).apply {
                text = "No saved pages yet."
                setTextColor(Color.GRAY)
                setPadding(0, 6, 0, 6)
            })
            return
        }

        files.forEach { file ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val open = Button(this).apply {
                text = file.name
                textSize = 11f
                setOnClickListener {
                    status.text = "Opening saved archive…"
                    webView.visibility = View.VISIBLE
                    webView.loadUrl("file://${file.absolutePath}")
                }
            }
            val delete = Button(this).apply {
                text = "Delete"
                setOnClickListener {
                    file.delete()
                    status.text = "Deleted ${file.name}"
                    refreshSavedPages()
                }
            }
            row.addView(open, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(delete)
            savedList.addView(row)
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}
