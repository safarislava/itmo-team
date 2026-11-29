package ru.ifmo.se.api.infrastructure.postgres.submission

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.submission.RunnerServer
import ru.ifmo.se.api.domain.submission.RunnerServerId

@Component
class RunnerServerEntityMapper {
    fun toDomain(entity: RunnerServerEntity): RunnerServer =
        RunnerServer(
            id = RunnerServerId(entity.id),
            ip = entity.ip,
        )

    fun toEntity(domain: RunnerServer): RunnerServerEntity =
        RunnerServerEntity(
            id = domain.id.value,
            ip = domain.ip,
        )
}
