package ru.ifmo.se.api.presentation.recruitment

import ru.ifmo.se.api.domain.recruitment.ApplicationStatus

data class HiringApplicationsResponse(
    val total: Int,
    val byStatus: Map<ApplicationStatus, Int>,
)
