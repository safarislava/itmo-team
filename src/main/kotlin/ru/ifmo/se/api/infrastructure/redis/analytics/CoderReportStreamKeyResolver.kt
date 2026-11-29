package ru.ifmo.se.api.infrastructure.redis.analytics

import org.springframework.stereotype.Component
import ru.ifmo.se.api.infrastructure.redis.common.KeyResolver
import java.time.Duration

@Component
class CoderReportStreamKeyResolver : KeyResolver {
    fun resolveKey(): String = STREAM_KEY

    override fun resolveKey(key: Any): String = STREAM_KEY

    override fun getTtl(): Duration = Duration.ZERO

    private companion object {
        private const val STREAM_KEY = "coder-report:queue:stream"
    }
}
