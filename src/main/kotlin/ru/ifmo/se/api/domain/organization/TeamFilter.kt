package ru.ifmo.se.api.domain.organization

data class TeamFilter(
    val companyId: CompanyId? = null,
    val name: String? = null,
)
