package ru.ifmo.se.api.domain.organization

import java.time.LocalDate

data class Company(
    val id: CompanyId,
    val name: String,
    val creationDate: LocalDate,
)
