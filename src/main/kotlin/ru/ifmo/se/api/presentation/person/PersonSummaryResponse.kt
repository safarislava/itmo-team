package ru.ifmo.se.api.presentation.person

import ru.ifmo.se.api.domain.person.PersonRole
import java.util.UUID

data class PersonSummaryResponse(
    val id: UUID,
    val name: String,
    val role: PersonRole,
)
