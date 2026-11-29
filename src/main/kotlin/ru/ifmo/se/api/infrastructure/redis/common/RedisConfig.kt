package ru.ifmo.se.api.infrastructure.redis.common

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer
import org.springframework.data.redis.serializer.StringRedisSerializer
import ru.ifmo.se.api.infrastructure.redis.auth.RefreshTokenEntity
import ru.ifmo.se.api.infrastructure.redis.submission.SubmissionQueueProperties
import tools.jackson.databind.ObjectMapper

@Configuration
@EnableConfigurationProperties(SubmissionQueueProperties::class)
class RedisConfig {
    @Bean
    fun refreshTokenRedisTemplate(
        connectionFactory: RedisConnectionFactory,
        objectMapper: ObjectMapper,
    ): RedisTemplate<String, RefreshTokenEntity> =
        RedisTemplate<String, RefreshTokenEntity>().apply {
            setConnectionFactory(connectionFactory)
            keySerializer = StringRedisSerializer()
            valueSerializer = JacksonJsonRedisSerializer(objectMapper, RefreshTokenEntity::class.java)
            afterPropertiesSet()
        }
}
