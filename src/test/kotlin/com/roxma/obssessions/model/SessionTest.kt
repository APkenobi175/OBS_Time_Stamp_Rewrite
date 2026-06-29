package com.roxma.obssessions.model

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class SessionTest {

    private val baseSession = Session(date = LocalDate.of(2026, 6, 29), number = 1)

    @Test
    fun `mark adds timestamp and returns new instance`() {
        val ts = Timestamp(elapsed = 5.minutes, comment = "funny")
        val updated = baseSession.mark(ts)

        assertEquals(1, updated.timestamps.size)
        assertEquals(ts, updated.timestamps[0])
        assertEquals(0, baseSession.timestamps.size, "original must not be mutated")
        assertNotSame(baseSession, updated)
    }

    @Test
    fun `mark preserves existing timestamps`() {
        val ts1 = Timestamp(elapsed = 1.minutes)
        val ts2 = Timestamp(elapsed = 2.minutes, comment = "second")
        val s = baseSession.mark(ts1).mark(ts2)

        assertEquals(2, s.timestamps.size)
        assertEquals(ts1, s.timestamps[0])
        assertEquals(ts2, s.timestamps[1])
    }

    @Test
    fun `editComment updates the right index`() {
        val s = baseSession
            .mark(Timestamp(elapsed = 1.minutes, comment = "a"))
            .mark(Timestamp(elapsed = 2.minutes, comment = "b"))

        val edited = s.editComment(1, "updated")

        assertEquals("a", edited.timestamps[0].comment)
        assertEquals("updated", edited.timestamps[1].comment)
        assertEquals("b", s.timestamps[1].comment, "original must not be mutated")
    }

    @Test
    fun `editComment at negative index returns same session`() {
        val s = baseSession.mark(Timestamp(elapsed = 1.minutes))
        val result = s.editComment(-1, "nope")
        assertEquals(s, result)
    }

    @Test
    fun `editComment at out-of-range index returns same session`() {
        val s = baseSession.mark(Timestamp(elapsed = 1.minutes))
        val result = s.editComment(5, "nope")
        assertEquals(s, result)
    }

    @Test
    fun `removeAt removes the right timestamp`() {
        val s = baseSession
            .mark(Timestamp(elapsed = 10.seconds))
            .mark(Timestamp(elapsed = 20.seconds))
            .mark(Timestamp(elapsed = 30.seconds))

        val removed = s.removeAt(1)

        assertEquals(2, removed.timestamps.size)
        assertEquals(10.seconds, removed.timestamps[0].elapsed)
        assertEquals(30.seconds, removed.timestamps[1].elapsed)
        assertEquals(3, s.timestamps.size, "original must not be mutated")
    }

    @Test
    fun `removeAt negative index returns same session`() {
        val s = baseSession.mark(Timestamp(elapsed = 1.minutes))
        assertEquals(s, s.removeAt(-1))
    }

    @Test
    fun `removeAt out-of-range index returns same session`() {
        val s = baseSession.mark(Timestamp(elapsed = 1.minutes))
        assertEquals(s, s.removeAt(10))
    }

    @Test
    fun `removeAt on empty session returns same session`() {
        assertEquals(baseSession, baseSession.removeAt(0))
    }
}
