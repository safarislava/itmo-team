package ru.ifmo.se.api.presentation.vacancy

import ru.ifmo.se.api.domain.vacancy.VacancyStatus

data class VacancyStatusRequest(
    val status: VacancyStatus,
)
