package de.kjell.zencompanion.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** A page pinned to the new-tab screen. Kept on this phone only: never synced to Zen. */
data class PinnedPage(val url: String, val title: String)

/** The phone's own pinned pages, shown as the Pinned row of the new-tab screen. */
object PinnedPages {
    private const val FILE = "pinned-pages.json"
    private const val MAX_PINS = 24

    private var file: File? = null
    private val _pins = MutableStateFlow<List<PinnedPage>>(emptyList())

    /** In the order they were pinned. */
    val pins: StateFlow<List<PinnedPage>> = _pins.asStateFlow()

    fun start(context: Context) {
        val stored = File(context.filesDir, FILE)
        file = stored
        val saved = runCatching { decode(stored.readText()) }.getOrDefault(emptyList())
        if (saved.isNotEmpty()) _pins.value = saved
    }

    fun isPinned(url: String): Boolean = _pins.value.any { it.url == url }

    /** Pins the page, or lets it go when it already is pinned. */
    fun toggle(url: String, title: String) {
        if (url.isEmpty()) return
        _pins.value = if (isPinned(url)) {
            _pins.value.filterNot { it.url == url }
        } else {
            (_pins.value + PinnedPage(url, title)).takeLast(MAX_PINS)
        }
        save()
    }

    fun remove(url: String) {
        _pins.value = _pins.value.filterNot { it.url == url }
        save()
    }

    private fun save() {
        val target = file ?: return
        runCatching { target.writeText(encode(_pins.value)) }
    }

    private fun encode(pins: List<PinnedPage>): String {
        val array = JSONArray()
        for (pin in pins) {
            array.put(JSONObject().put("url", pin.url).put("title", pin.title))
        }
        return array.toString()
    }

    private fun decode(text: String): List<PinnedPage> {
        val array = JSONArray(text)
        return (0 until array.length()).mapNotNull { index ->
            val entry = array.optJSONObject(index) ?: return@mapNotNull null
            val url = entry.optString("url")
            if (url.isEmpty()) null else PinnedPage(url, entry.optString("title"))
        }
    }
}
