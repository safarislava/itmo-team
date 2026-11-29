package ru.ifmo.se.api.infrastructure.redis.common

import java.time.Duration

interface KeyResolver {
    fun resolveKey(key: Any): String

    fun getTtl(): Duration
}
