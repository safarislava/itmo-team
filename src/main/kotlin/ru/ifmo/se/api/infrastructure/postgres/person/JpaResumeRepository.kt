package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface JpaResumeRepository : JpaRepository<ResumeEntity, UUID> {
    @Query("SELECT r.s3key FROM ResumeEntity r WHERE r.s3key IN :keys")
    fun findExistingS3Keys(
        @Param("keys") keys: Collection<String>,
    ): Set<String>
}
