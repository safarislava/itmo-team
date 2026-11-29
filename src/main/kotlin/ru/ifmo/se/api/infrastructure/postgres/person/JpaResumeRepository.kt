package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaResumeRepository : JpaRepository<ResumeEntity, UUID>
