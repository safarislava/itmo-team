package ru.ifmo.se.api.domain.vacancy

import ru.ifmo.se.api.domain.organization.CompanyId
import java.time.Instant

data class VacancySummary(
    val id: VacancyId,
    val title: String,
    val city: String?,
    val salary: Int?,
    val status: VacancyStatus,
    val createdAt: Instant,
    val companyId: CompanyId,
    val companyName: String,
)
