package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaSkillRepository : JpaRepository<SkillEntity, UUID> {
    fun findAllByOrderByNameAsc(): List<SkillEntity>

    fun findByNameContainingIgnoreCaseOrderByNameAsc(search: String): List<SkillEntity>
}
