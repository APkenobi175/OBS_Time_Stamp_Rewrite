package com.roxma.obssessions.model

import java.time.LocalDate

data class Session(
    val date: LocalDate = LocalDate.now(),
    val number: Int = 1,
    val timestamps: List<Timestamp> = emptyList(),
) {
    fun mark(ts: Timestamp): Session =
        copy(timestamps = timestamps + ts)

    fun editComment(index: Int, text: String): Session {
        if (index !in timestamps.indices) return this
        return copy(
            timestamps = timestamps.toMutableList().apply {
                this[index] = this[index].copy(comment = text)
            }
        )
    }

    fun removeAt(index: Int): Session {
        if (index !in timestamps.indices) return this
        return copy(
            timestamps = timestamps.toMutableList().apply { removeAt(index) }
        )
    }
}
