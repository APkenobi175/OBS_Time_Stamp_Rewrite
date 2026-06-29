package com.roxma.obssessions.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class TimeFormatTest {

    @Test
    fun `zero duration formats as 00 00 00`() {
        assertEquals("00:00:00", 0.seconds.toHhMmSs())
    }

    @Test
    fun `seconds only pads correctly`() {
        assertEquals("00:00:05", 5.seconds.toHhMmSs())
        assertEquals("00:00:59", 59.seconds.toHhMmSs())
    }

    @Test
    fun `minutes and seconds`() {
        assertEquals("00:01:30", 90.seconds.toHhMmSs())
        assertEquals("00:10:00", 10.minutes.toHhMmSs())
    }

    @Test
    fun `hours minutes seconds`() {
        assertEquals("01:00:00", 1.hours.toHhMmSs())
        assertEquals("01:23:45", (1.hours + 23.minutes + 45.seconds).toHhMmSs())
    }

    @Test
    fun `multi-hour values`() {
        assertEquals("10:00:00", 10.hours.toHhMmSs())
        assertEquals("99:59:59", (99.hours + 59.minutes + 59.seconds).toHhMmSs())
    }

    @Test
    fun `parse zero`() {
        assertEquals(0.seconds, parseHhMmSs("00:00:00"))
    }

    @Test
    fun `parse typical value`() {
        assertEquals(1.hours + 23.minutes + 45.seconds, parseHhMmSs("01:23:45"))
    }

    @Test
    fun `parse multi-hour`() {
        assertEquals(10.hours + 5.minutes + 30.seconds, parseHhMmSs("10:05:30"))
    }

    @Test
    fun `round trip`() {
        val durations = listOf(
            0.seconds,
            1.seconds,
            59.seconds,
            1.minutes,
            1.hours,
            1.hours + 23.minutes + 45.seconds,
            99.hours + 59.minutes + 59.seconds,
        )
        for (d in durations) {
            assertEquals(d, parseHhMmSs(d.toHhMmSs()), "Round-trip failed for $d")
        }
    }

    @Test
    fun `parse rejects invalid format`() {
        assertFailsWith<IllegalArgumentException> { parseHhMmSs("12:34") }
        assertFailsWith<NumberFormatException> { parseHhMmSs("ab:cd:ef") }
    }
}
