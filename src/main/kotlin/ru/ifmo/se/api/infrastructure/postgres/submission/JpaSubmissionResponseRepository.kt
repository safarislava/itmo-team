package ru.ifmo.se.api.infrastructure.postgres.submission

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaSubmissionResponseRepository : JpaRepository<SubmissionResponseEntity, UUID>
