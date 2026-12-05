package com.vdl.app

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

/** اسم المجلد داخل Downloads على الهاتف */
const val FOLDER = "VideoDownloader"
const val FOLDER_LABEL = "Download/VideoDownloader"

// ───────────────────────── النماذج ─────────────────────────

enum class St { RUNNING, DONE, ERROR, CANCELED }

/** جودة فيديو واحدة + حجمها الكلي (فيديو + صوت) المتوقع قبل التنزيل. bytes = 0 يعني غير معروف */
data class QOpt(
    val q: Int, val bytes: Long, val approx: Boolean, val needsAudio: Boolean,
    val label: String? = null, val tag: String? = null
)

/** رمز خيار "الصور" في منشورات الصور (سلايد شو) */
const val PHOTO_Q = -1

/** روابط مباشرة (من الخدمة البديلة) بدل yt-dlp */
data class Direct(val videoUrls: Map<Int, String>, val musicUrl: String?, val images: List<String>)

data class Info(
    val url: String, val title: String, val thumb: String?, val by: String,
    val dur: Long, val site: String,
    val opts: List<QOpt>,               // الجودات المتاحة من الأعلى للأقل
    val audioBytes: Long, val audioApprox: Boolean,
    val hasVideo: Boolean,
    val report: String = "",
    val direct: Direct? = null,
    val note: String = ""
)

/** طلب تنزيل (محفوظ داخل المهمة لإعادة المحاولة) */
data class Req(val info: Info, val audio: Boolean, val q: Int?, val afmt: String)

data class Task(
    val id: String, val title: String, val thumb: String?, val label: String, val req: Req,
    val st: St = St.RUNNING, val p: Float = 0f,
    val speed: String = "", val eta: String = "", val phase: String = "",
    val total: Long = 0L, val msg: String = ""
)

/** عنصر محفوظ في ذاكرة التطبيق (المكتبة) */
data class Item(
    val id: String, val title: String, val thumb: String?, val uri: String, val mime: String,
    val bytes: Long, val quality: String, val audio: Boolean, val dur: Long, val at: Long, val site: String,
    val more: List<String> = emptyList()   // باقي ملفات المنشور (صور السلايد شو)
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("title", title); put("thumb", thumb ?: ""); put("uri", uri); put("mime", mime)
        put("bytes", bytes); put("quality", quality); put("audio", audio); put("dur", dur); put("at", at); put("site", site); put("more", JSONArray(more))
    }

    companion object {
        fun from(o: JSONObject) = Item(
            id = o.getString("id"), title = o.optString("title"),
            thumb = o.optString("thumb").takeIf { it.isNotBlank() },
            uri = o.getString("uri"), mime = o.optString("mime"), bytes = o.optLong("bytes"),
            quality = o.optString("quality"), audio = o.optBoolean("audio"), dur = o.optLong("dur"),
            at = o.optLong("at"), site = o.optString("site"),
            more = o.optJSONArray("more")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
        )
    }
}

class PhotoPost : Exception("photo post")

class NoSpace(val need: Long, val free: Long) : Exception("no space")

// ───────────────────────── الذاكرة الداخلية (سجل التنزيلات) ─────────────────────────

object Store {
    val items = MutableStateFlow<List<Item>>(emptyList())
    private lateinit var file: File
    private lateinit var thumbs: File
    private val lock = Any()

    fun init(ctx: Context) {
        file = File(ctx.filesDir, "history.json")
        thumbs = File(ctx.filesDir, "thumbs").apply { mkdirs() }
        try {
            if (file.exists()) {
                val a = JSONArray(file.readText())
                items.value = (0 until a.length()).mapNotNull {
                    try { Item.from(a.getJSONObject(it)) } catch (e: Throwable) { null }
                }.sortedByDescending { it.at }
            }
        } catch (e: Throwable) { /* ملف تالف: نبدأ من جديد */ }
    }

    private fun persist(l: List<Item>) {
        synchronized(lock) {
            try {
                val a = JSONArray()
                l.forEach { a.put(it.toJson()) }
                val tmp = File(file.parentFile, "history.json.tmp")
                tmp.writeText(a.toString())
                if (!tmp.renameTo(file)) {
                    file.writeText(a.toString())
                    tmp.delete()
                }
            } catch (e: Throwable) {
                // تجاهل: المحاولة التالية ستعيد الكتابة
            }
        }
    }

    fun add(i: Item) {
        val l = (listOf(i) + items.value.filterNot { it.id == i.id }).sortedByDescending { it.at }
        items.value = l
        persist(l)
    }

    fun remove(ctx: Context, id: String, deleteFile: Boolean) {
        val it = items.value.firstOrNull { x -> x.id == id } ?: return
        if (deleteFile) (listOf(it.uri) + it.more).forEach { u -> try { ctx.contentResolver.delete(Uri.parse(u), null, null) } catch (e: Throwable) { } }
        val th = it.thumb
        if (th != null && th.startsWith("/")) File(th).delete()
        val l = items.value.filterNot { x -> x.id == id }
        items.value = l
        persist(l)
    }

    /** يحذف من السجل العناصر التي مُسح ملفها من الجهاز */
    fun prune(ctx: Context) {
        val keep = items.value.filter { exists(ctx, it.uri) }
        if (keep.size != items.value.size) { items.value = keep; persist(keep) }
    }

    private fun exists(ctx: Context, uri: String): Boolean = try {
        ctx.contentResolver.query(Uri.parse(uri), arrayOf(MediaStore.MediaColumns._ID), null, null, null)
            ?.use { it.moveToFirst() } ?: true
    } catch (e: Throwable) { true }
}

// ───────────────────────── تفضيلات بسيطة (تذكّر آخر اختيار) ─────────────────────────

object Prefs {
    private lateinit var sp: SharedPreferences
    fun init(c: Context) { sp = c.getSharedPreferences("prefs", Context.MODE_PRIVATE) }

    var audio: Boolean
        get() = sp.getBoolean("audio", false)
        set(v) { sp.edit().putBoolean("audio", v).apply() }
    var q: Int
        get() = sp.getInt("q", 1080)
        set(v) { sp.edit().putInt("q", v).apply() }
    var lastUpdate: Long
        get() = sp.getLong("lu", 0L)
        set(v) { sp.edit().putLong("lu", v).apply() }
    var afmt: String
        get() = sp.getString("afmt", "mp3") ?: "mp3"
        set(v) { sp.edit().putString("afmt", v).apply() }
}

// ───────────────────────── دوال مساعدة للعرض ─────────────────────────

fun fmtSize(b: Long): String {
    if (b <= 0) return ""
    val kb = 1024.0
    val mb = kb * kb
    val gb = mb * kb
    val s = when {
        b >= gb -> String.format(Locale.US, "%.2f GB", b / gb)
        b >= mb -> String.format(Locale.US, "%.1f MB", b / mb)
        else -> String.format(Locale.US, "%d KB", maxOf(1L, (b / kb).toLong()))
    }
    return "\u200E$s"
}

fun sizeLabel(b: Long, approx: Boolean): String =
    if (b <= 0) "غير معروف" else (if (approx) "\u200E~" else "") + fmtSize(b)

fun qLabel(q: Int): String = when {
    q >= 4300 -> "8K"
    q >= 2100 -> "4K"
    q >= 1400 -> "2K"
    else -> "\u200E${q}p"
}

fun qTag(q: Int): String = when {
    q >= 4300 -> "Ultra HD 8K"
    q >= 2100 -> "Ultra HD"
    q >= 1400 -> "Quad HD"
    q >= 1000 -> "Full HD"
    q >= 700 -> "HD"
    q >= 450 -> "قياسية SD"
    q >= 300 -> "توفير بيانات"
    else -> "أقل حجم"
}

/** تقدير حجم MP3 (VBR جودة 0 ≈ 245kbps) */
fun Info.mp3Bytes(): Long = if (dur > 0) dur * 245_000L / 8 else 0L

fun fmtDur(s: Long): String = when {
    s <= 0 -> ""
    s >= 3600 -> "%d:%02d:%02d".format(s / 3600, s % 3600 / 60, s % 60)
    else -> "%d:%02d".format(s / 60, s % 60)
}

/** يستخرج أول رابط من النص (مع حذف علامات الترقيم الملتصقة به) */
fun cleanUrl(raw: String): String? =
    Regex("https?://\\S+").find(raw)?.value
        ?.trimEnd('.', ',', ')', '(', '"', '\'', '،', '؛', '!', '؟', '…', '>', ']')
        ?.takeIf { it.length > 8 }
