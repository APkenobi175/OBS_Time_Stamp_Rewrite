package com.roxma.obssessions.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

fun Duration.toHhMmSs(): String {
    val total = inWholeSeconds
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return "%02d:%02d:%02d".format(h, m, s)
}

fun parseHhMmSs(text: String): Duration {
    val parts = text.split(":")
    require(parts.size == 3) { "Expected HH:MM:SS, got: $text" }
    val h = parts[0].toLong()
    val m = parts[1].toLong()
    val s = parts[2].toLong()
    return h.hours + m.minutes + s.seconds
}
