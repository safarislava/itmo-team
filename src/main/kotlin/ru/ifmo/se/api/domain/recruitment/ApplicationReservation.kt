package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.person.PersonId
import java.time.Instant

data class ApplicationReservation(
    val applicationId: ApplicationId,
    val hrId: PersonId,
    val expiresAt: Instant,
    val createdAt: Instant = Instant.now(),
)
