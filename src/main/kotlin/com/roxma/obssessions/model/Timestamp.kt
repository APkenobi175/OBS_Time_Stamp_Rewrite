package com.roxma.obssessions.model

import kotlin.time.Duration

data class Timestamp(
    val elapsed: Duration,
    val comment: String = "",
)
