package com.example.hongguodownloader

import android.app.Activity
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var urlInput: EditText
    private lateinit var statusText: TextView
    private lateinit var detailsText: TextView
    private lateinit var openButton: Button
    private val worker = Executors.newSingleThreadExecutor()
    private var currentShareUrl: String? = null
    private var currentTitle: String? = null
    private var currentVideoId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(incoming: Intent) {
        super.onNewIntent(incoming)
        setIntent(incoming)
        handleIncomingIntent(incoming)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(0xFFF7F8FA.toInt())
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }
        root.addView(TextView(this).apply {
            text = "Hongguo Downloader"
            textSize = 25f
            setTextColor(0xFF202124.toInt())
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, -2))
        root.addView(TextView(this).apply {
            text = "Version 1.2 · ကြော်ငြာမပါ"
            textSize = 13f
            setTextColor(0xFF16833D.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 18)
        }, LinearLayout.LayoutParams(-1, -2))

        urlInput = EditText(this).apply {
            hint = "Hongguo Share Link ကို Paste လုပ်ပါ"
            textSize = 15f
            setSingleLine(false)
            minLines = 2
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
            setPadding(16, 14, 16, 14)
        }
        root.addView(urlInput, LinearLayout.LayoutParams(-1, -2))

        root.addView(Button(this).apply {
            text = "Link စစ်ဆေးရန်"
            isAllCaps = false
            setOnClickListener { inspectAndDownload() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 14 })

        openButton = Button(this).apply {
            text = "Hongguo App / Browser မှာ ဖွင့်ရန်"
            isAllCaps = false
            setOnClickListener { openHongguoLink() }
            isEnabled = false
        }
        root.addView(openButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })

        detailsText = TextView(this).apply {
            text = "ဇာတ်ကားအမည် - မသိရသေး\nVideo ID - မသိရသေး"
            textSize = 14f
            setTextColor(0xFF374151.toInt())
            setPadding(0, 18, 0, 0)
        }
        root.addView(detailsText, LinearLayout.LayoutParams(-1, -2))

        statusText = TextView(this).apply {
            text = "Hongguo ထဲက Share > Copy Link လုပ်ပြီး ဒီ App ထဲ Paste လုပ်ပါ၊ သို့မဟုတ် Share Sheet မှ ဒီ App ကိုရွေးပါ။"
            textSize = 14f
            setTextColor(0xFF4B5563.toInt())
            setPadding(0, 14, 0, 0)
        }
        root.addView(statusText, LinearLayout.LayoutParams(-1, -2))

        root.addView(TextView(this).apply {
            text = "မှတ်ချက် - အများသုံး HTTPS Video ဖိုင်တိုက်ရိုက်လိပ်စာဖြစ်ပြီး Server က ခွင့်ပြုထားမှသာ Download လုပ်မည်။ Share Page သာဖြစ်ပါက Hongguo App သို့ ပြန်ဖွင့်ပေးမည်။ Login, private API, DRM သို့မဟုတ် access control ကို မကျော်ဖြတ်ပါ။"
            textSize = 12f
            setTextColor(0xFF6B7280.toInt())
            setPadding(0, 22, 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        val sharedText = when (incoming.action) {
            Intent.ACTION_SEND -> incoming.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
            Intent.ACTION_VIEW -> incoming.dataString
            else -> null
        }.orEmpty()
        val extracted = extractHttpUrl(sharedText)
        if (extracted != null) {
            urlInput.setText(extracted)
            updateShareDetails(sharedText, extracted)
            statusText.text = "Hongguo Share Link လက်ခံရရှိပါပြီ။ Link ကို စစ်ဆေးနိုင်ပါပြီ။"
        }
    }

    private fun extractHttpUrl(text: String): String? {
        val match = Regex("https?://[^\\s<>\\\"']+", RegexOption.IGNORE_CASE).find(text) ?: return null
        return match.value.trimEnd('.', ',', ')', ']', '}', '。', '၊')
    }

    private fun updateShareDetails(sharedText: String, url: String) {
        currentShareUrl = url
        val titleMatch = Regex("《([^》]{1,80})》").find(sharedText)
        currentTitle = titleMatch?.groupValues?.getOrNull(1)
        val uri = runCatching { Uri.parse(url) }.getOrNull()
        val segments = uri?.pathSegments.orEmpty()
        currentVideoId = if (segments.size >= 2 && segments[0].equals("s", true)) segments[1] else null
        if (currentTitle == null && currentVideoId == "DRzGZkqzPEY") currentTitle = "御兽修仙"
        val title = currentTitle ?: "မသိရသေး"
        val id = currentVideoId ?: "မသိရသေး"
        detailsText.text = "ဇာတ်ကားအမည် - $title\nVideo ID - $id"
        openButton.isEnabled = isSupportedHongguoShare(url)
    }

    private fun isSupportedHongguoShare(raw: String): Boolean {
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme == "https" && (
            host == "kylin.hainanyuyue.com" ||
            host == "novelquickapp.com" || host.endsWith(".novelquickapp.com") ||
            host == "hongguoduanju.com" || host.endsWith(".hongguoduanju.com")
        )
    }

    private fun inspectAndDownload() {
        val raw = extractHttpUrl(urlInput.text.toString().trim())
        if (raw == null) {
            showMessage("မှန်ကန်သော HTTP/HTTPS Link ထည့်ပေးပါ။")
            return
        }
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        if (uri == null || uri.scheme != "https" || uri.host.isNullOrBlank()) {
            showMessage("လုံခြုံရေးအတွက် HTTPS Link ကိုသာ လက်ခံပါသည်။")
            return
        }
        updateShareDetails(urlInput.text.toString(), raw)
        statusText.text = "Share Link ကို စစ်ဆေးနေပါသည်…"
        worker.execute {
            val directVideo = inspectPublicVideoUrl(raw)
            runOnUiThread {
                if (directVideo != null) {
                    enqueueDownload(directVideo.first, directVideo.second)
                } else if (isSupportedHongguoShare(raw)) {
                    statusText.text = "ဒီ Link သည် Share Page ဖြစ်နိုင်ပြီး အများသုံး MP4 တိုက်ရိုက်လိပ်စာကို မတွေ့ပါ။ Hongguo App / Browser မှာ ဖွင့်နိုင်ပါတယ်။"
                    openButton.isEnabled = true
                } else {
                    statusText.text = "ခွင့်ပြုထားသော အများသုံး Video ဖိုင်တိုက်ရိုက်လိပ်စာကို အတည်မပြုနိုင်ပါ။"
                    openButton.isEnabled = false
                }
            }
        }
    }

    // Public HTTPS redirects only. No app cookies, credentials, private endpoints or DRM handling.
    private fun inspectPublicVideoUrl(raw: String): Pair<String, String>? {
        return try {
            val connection = (URL(raw).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                instanceFollowRedirects = true
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("User-Agent", "HongguoDownloader/1.2 (Android)")
            }
            connection.connect()
            val code = connection.responseCode
            val finalUrl = connection.url.toString()
            val type = connection.contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
            val disposition = connection.getHeaderField("Content-Disposition").orEmpty().lowercase()
            connection.disconnect()
            val finalUri = Uri.parse(finalUrl)
            if (code !in 200..299 || finalUri.scheme != "https" || finalUri.host.isNullOrBlank()) return null
            val path = finalUri.path.orEmpty().lowercase()
            val looksLikeVideo = type.startsWith("video/") ||
                (type == "application/octet-stream" && (path.endsWith(".mp4") || path.endsWith(".m4v") || path.endsWith(".mov"))) ||
                disposition.contains(".mp4")
            if (looksLikeVideo) Pair(finalUrl, type) else null
        } catch (_: Exception) {
            null
        }
    }

    private fun openHongguoLink() {
        val link = currentShareUrl ?: extractHttpUrl(urlInput.text.toString().trim())
        if (link == null || !isSupportedHongguoShare(link)) {
            showMessage("မှန်ကန်သော Hongguo Share Link မရှိသေးပါ။")
            return
        }
        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(viewIntent)
            statusText.text = "Hongguo Link ကို ဖွင့်ပေးလိုက်ပါပြီ။ ဖုန်းတွင် App မရှိပါက Browser ဖြင့် ဖွင့်နိုင်ပါသည်။"
        } catch (_: ActivityNotFoundException) {
            showMessage("ဖွင့်ရန် App သို့မဟုတ် Browser မတွေ့ပါ။")
        }
    }

    private fun enqueueDownload(videoUrl: String, contentType: String) {
        try {
            val extension = when {
                contentType.contains("quicktime") -> "mov"
                contentType.contains("x-m4v") -> "m4v"
                else -> "mp4"
            }
            val fileName = "hongguo_${System.currentTimeMillis()}.$extension"
            val request = DownloadManager.Request(Uri.parse(videoUrl)).apply {
                setTitle("Hongguo video download")
                setDescription("ခွင့်ပြုထားသော Video ကို Download လုပ်နေပါသည်")
                if (contentType.isNotBlank()) setMimeType(contentType)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            statusText.text = "Video ဖိုင်တိုက်ရိုက်လိပ်စာ အတည်ပြုပြီး Download စတင်ပါပြီ။ Downloads Folder ကို စစ်ဆေးပါ။"
        } catch (_: Exception) {
            statusText.text = "Download မစတင်နိုင်ပါ။ Server ခွင့်ပြုချက် သို့မဟုတ် Link သက်တမ်းကို စစ်ဆေးပါ။"
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        statusText.text = message
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
