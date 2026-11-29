package ru.ifmo.se.api.presentation.person

import java.util.UUID

data class ResumeResponse(
    val id: UUID,
    val filename: String,
)
