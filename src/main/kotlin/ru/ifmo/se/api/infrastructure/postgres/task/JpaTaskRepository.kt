package ru.ifmo.se.api.infrastructure.postgres.task

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

interface JpaTaskRepository :
    JpaRepository<TaskEntity, UUID>,
    JpaSpecificationExecutor<TaskEntity>
