package ru.ifmo.se.api.presentation.recruitment

import ru.ifmo.se.api.domain.recruitment.ApplicationStatus

data class ApplicationStatusRequest(
    val status: ApplicationStatus,
)
