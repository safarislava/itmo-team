package ru.ifmo.se.api.infrastructure.postgres.contest

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaContestTaskRepository : JpaRepository<ContestTaskEntity, ContestTaskId> {
    fun findByIdContestId(contestId: UUID): List<ContestTaskEntity>

    fun findByIdContestIdAndIdTaskId(
        contestId: UUID,
        taskId: UUID,
    ): ContestTaskEntity?

    fun deleteByIdContestIdAndIdTaskId(
        contestId: UUID,
        taskId: UUID,
    )
}
