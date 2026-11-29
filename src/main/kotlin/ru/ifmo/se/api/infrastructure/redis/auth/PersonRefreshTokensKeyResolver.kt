package ru.ifmo.se.api.infrastructure.redis.auth

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.auth.RefreshTokenPolicy
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.infrastructure.redis.common.KeyResolver
import java.time.Duration

@Component
class PersonRefreshTokensKeyResolver(
    private val refreshTokenPolicy: RefreshTokenPolicy,
) : KeyResolver {
    override fun resolveKey(key: Any): String {
        val id = (key as? PersonId) ?: PersonId.from(key.toString())
        return "auth:refresh-token:person:$id"
    }

    override fun getTtl(): Duration = Duration.ofSeconds(refreshTokenPolicy.expirationSeconds)
}
