package ru.ifmo.se.api.application.vacancy

import ru.ifmo.se.api.domain.recruitment.ApplicationId

data class VacancyStatusResultDto(
    val details: VacancyDetails,
    val rejectedApplicationIds: List<ApplicationId>,
)
