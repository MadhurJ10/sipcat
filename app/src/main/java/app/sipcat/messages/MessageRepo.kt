package app.sipcat.messages

import android.content.Context
import app.sipcat.data.Prefs
import org.json.JSONObject
import kotlin.random.Random

class MessagePicker(
    private val pools: Map<String, List<String>>,
    private val rawLoveNotes: List<String>,
    private val getLastIndex: (String) -> Int,
    private val setLastIndex: (String, Int) -> Unit,
    private val random: Random = Random.Default
) {
    private val loveNotes: List<String> = rawLoveNotes
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith(PLACEHOLDER_PREFIX) }

    fun pick(category: String, name: String): String {
        val list = pools[category].orEmpty()
        if (list.isEmpty()) return ""
        val lastIdx = getLastIndex(category)
        val idx = pickNonRepeatingIndex(list.size, lastIdx)
        setLastIndex(category, idx)
        return formatName(list[idx], name)
    }

    fun pickLoveNoteOrNull(name: String): String? {
        if (loveNotes.isEmpty()) return null
        val lastIdx = getLastIndex(LOVE_NOTE_CATEGORY)
        val idx = pickNonRepeatingIndex(loveNotes.size, lastIdx)
        setLastIndex(LOVE_NOTE_CATEGORY, idx)
        return formatName(loveNotes[idx], name)
    }

    fun pickLoveNoteOrFallback(fallbackCategory: String, name: String): String {
        return pickLoveNoteOrNull(name) ?: pick(fallbackCategory, name)
    }

    private fun pickNonRepeatingIndex(size: Int, lastIdx: Int): Int {
        if (size <= 1) return 0
        var idx = random.nextInt(size)
        if (idx == lastIdx) {
            idx = (idx + 1 + random.nextInt(size - 1)) % size
        }
        return idx
    }

    private fun formatName(template: String, name: String): String {
        val cleanName = name.trim().ifEmpty { "friend" }
        return template.replace("{name}", cleanName)
    }

    companion object {
        const val PLACEHOLDER_PREFIX = "REPLACE ME"
        private const val LOVE_NOTE_CATEGORY = "_love_notes"
    }
}

class MessageRepo(
    private val context: Context,
    private val prefs: Prefs
) {
    private val picker: MessagePicker by lazy {
        val pools = loadPoolsFromAssets()
        val notes = loadLoveNotesFromAssets()
        MessagePicker(
            pools = pools,
            rawLoveNotes = notes,
            getLastIndex = { prefs.getLastMsgIndex(it) },
            setLastIndex = { cat, idx -> prefs.setLastMsgIndex(cat, idx) }
        )
    }

    fun pick(category: String, name: String): String = picker.pick(category, name)

    fun pickLoveNoteOrFallback(fallbackCategory: String, name: String): String =
        picker.pickLoveNoteOrFallback(fallbackCategory, name)

    fun pickLoveNoteOrNull(name: String): String? = picker.pickLoveNoteOrNull(name)

    fun nextReminderBody(
        isFirstOfDay: Boolean,
        isLastOfDay: Boolean,
        isBehind: Boolean,
        name: String
    ): String {
        val count = prefs.incrementReminderCounter()
        if (count % 7 == 0) {
            picker.pickLoveNoteOrNull(name)?.let { return it }
        }
        val category = when {
            isFirstOfDay -> "morning"
            isLastOfDay -> "night"
            isBehind -> "behind"
            else -> "reminder"
        }
        return picker.pick(category, name)
    }

    private fun loadPoolsFromAssets(): Map<String, List<String>> {
        val text = context.assets.open("messages.json").bufferedReader().use { it.readText() }
        val json = JSONObject(text)
        val result = mutableMapOf<String, List<String>>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key.startsWith("_")) continue
            val arr = json.optJSONArray(key) ?: continue
            val items = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) items.add(item)
            }
            result[key] = items
        }
        return result
    }

    private fun loadLoveNotesFromAssets(): List<String> {
        val text = context.assets.open("love_notes.json").bufferedReader().use { it.readText() }
        val json = JSONObject(text)
        val arr = json.optJSONArray("notes") ?: return emptyList()
        val notes = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            notes.add(arr.optString(i))
        }
        return notes
    }
}
