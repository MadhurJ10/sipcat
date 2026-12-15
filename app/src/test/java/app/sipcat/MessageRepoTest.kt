package app.sipcat

import app.sipcat.messages.MessagePicker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class MessageRepoTest {

    @Test
    fun `never repeats the same message consecutively`() {
        val lastIndices = mutableMapOf<String, Int>()
        val picker = MessagePicker(
            pools = mapOf("drank" to listOf("One", "Two")),
            rawLoveNotes = emptyList(),
            getLastIndex = { lastIndices[it] ?: -1 },
            setLastIndex = { cat, idx -> lastIndices[cat] = idx },
            random = Random(42)
        )
        var prev = picker.pick("drank", "Maya")
        repeat(20) {
            val next = picker.pick("drank", "Maya")
            assertNotEquals(prev, next)
            prev = next
        }
    }

    @Test
    fun `replaces name placeholder and falls back to friend when blank`() {
        val picker = MessagePicker(
            pools = mapOf("morning" to listOf("Hi {name}!")),
            rawLoveNotes = emptyList(),
            getLastIndex = { -1 },
            setLastIndex = { _, _ -> }
        )
        assertEquals("Hi Maya!", picker.pick("morning", "Maya"))
        assertEquals("Hi friend!", picker.pick("morning", "   "))
    }

    @Test
    fun `filters out REPLACE ME love notes and falls back to regular pool`() {
        val picker = MessagePicker(
            pools = mapOf("goal_reached" to listOf("Goal done, {name}!")),
            rawLoveNotes = listOf(
                "REPLACE ME: sample 1",
                "REPLACE ME: sample 2"
            ),
            getLastIndex = { -1 },
            setLastIndex = { _, _ -> }
        )
        assertNull(picker.pickLoveNoteOrNull("Maya"))
        assertEquals("Goal done, Maya!", picker.pickLoveNoteOrFallback("goal_reached", "Maya"))
    }

    @Test
    fun `returns valid love note when non-placeholder notes exist`() {
        val picker = MessagePicker(
            pools = mapOf("goal_reached" to listOf("Regular")),
            rawLoveNotes = listOf(
                "REPLACE ME: sample",
                "So proud of you, {name}!"
            ),
            getLastIndex = { -1 },
            setLastIndex = { _, _ -> }
        )
        assertEquals("So proud of you, Maya!", picker.pickLoveNoteOrFallback("goal_reached", "Maya"))
    }
}
