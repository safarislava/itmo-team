package ru.ifmo.se.api.infrastructure.postgres.task

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface JpaTestRepository : JpaRepository<TestEntity, UUID> {
    fun findByTaskId(taskId: UUID): List<TestEntity>

    fun findByTaskIdAndIsHiddenFalse(taskId: UUID): List<TestEntity>

    fun deleteByTaskId(taskId: UUID)

    @Query("SELECT t.inputS3key FROM TestEntity t WHERE t.inputS3key IN :keys")
    fun findExistingInputS3Keys(
        @Param("keys") keys: Collection<String>,
    ): Set<String>

    @Query("SELECT t.outputS3key FROM TestEntity t WHERE t.outputS3key IN :keys")
    fun findExistingOutputS3Keys(
        @Param("keys") keys: Collection<String>,
    ): Set<String>
}
