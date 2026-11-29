package ru.ifmo.se.api.domain.auth

import ru.ifmo.se.api.domain.person.PersonId
import java.time.Instant

class RefreshToken(
    val personId: PersonId,
    val tokenHash: String,
    val expiresAt: Instant,
    val createdAt: Instant,
    val revoked: Boolean,
) {
    fun isExpired(now: Instant = Instant.now()): Boolean = now.isAfter(expiresAt)

    fun isValid(now: Instant = Instant.now()): Boolean = !revoked && !isExpired(now)
}
