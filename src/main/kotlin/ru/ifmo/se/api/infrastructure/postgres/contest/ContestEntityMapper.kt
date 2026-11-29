package ru.ifmo.se.api.infrastructure.postgres.contest

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.contest.Contest
import ru.ifmo.se.api.domain.contest.ContestId

@Component
class ContestEntityMapper {
    fun toDomain(entity: ContestEntity): Contest =
        Contest(
            id = ContestId(entity.id),
            name = entity.name,
            scheduledTime = entity.scheduledTime,
            duration = entity.duration,
        )

    fun toEntity(domain: Contest): ContestEntity =
        ContestEntity(
            id = domain.id.value,
            name = domain.name,
            scheduledTime = domain.scheduledTime,
            duration = domain.duration,
        )
}
