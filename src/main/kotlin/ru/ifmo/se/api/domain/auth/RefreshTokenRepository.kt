package ru.ifmo.se.api.domain.auth

import ru.ifmo.se.api.domain.person.PersonId

interface RefreshTokenRepository {
    fun findByTokenHash(tokenHash: String): RefreshToken?

    fun consumeByTokenHash(tokenHash: String): RefreshToken?

    fun save(token: RefreshToken): RefreshToken

    fun revokeAllByPersonId(personId: PersonId)
}
