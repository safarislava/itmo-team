package ru.ifmo.se.api.domain.person

import ru.ifmo.se.api.domain.vacancy.WorkFormat
import java.util.UUID

data class Form(
    val id: FormId,
    val candidateId: PersonId,
    val university: String?,
    val motivation: String?,
    val petProjects: String?,
    val jobExp: String?,
    val workFormat: WorkFormat?,
    val skillIds: List<UUID> = emptyList(),
)
