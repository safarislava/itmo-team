package ru.ifmo.se.api.application.organization

data class CreateCompanyCommand(
    val name: String,
)

data class UpdateCompanyCommand(
    val name: String,
)
