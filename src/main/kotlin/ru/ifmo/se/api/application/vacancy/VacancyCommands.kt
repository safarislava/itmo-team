package ru.ifmo.se.api.application.vacancy

import ru.ifmo.se.api.domain.person.SkillId
import ru.ifmo.se.api.domain.vacancy.VacancyStatus

data class CreateVacancyCommand(
    val title: String,
    val description: String,
    val city: String?,
    val salary: Int?,
    val skillIds: List<SkillId>,
)

data class UpdateVacancyCommand(
    val title: String,
    val description: String,
    val city: String?,
    val salary: Int?,
    val skillIds: List<SkillId>,
)

data class UpdateVacancyStatusCommand(
    val status: VacancyStatus,
)
