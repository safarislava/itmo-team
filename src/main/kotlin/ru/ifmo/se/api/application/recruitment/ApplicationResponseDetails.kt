package ru.ifmo.se.api.application.recruitment

import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.recruitment.ApplicationResponse

data class ApplicationResponseDetails(
    val response: ApplicationResponse,
    val hr: Person,
)
