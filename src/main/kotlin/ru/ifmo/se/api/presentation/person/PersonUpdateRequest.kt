package ru.ifmo.se.api.presentation.person

import ru.ifmo.se.api.domain.person.PersonRole
import java.util.UUID

data class PersonUpdateRequest(
    val role: PersonRole,
    val companyId: UUID? = null,
    val teamId: UUID? = null,
)
