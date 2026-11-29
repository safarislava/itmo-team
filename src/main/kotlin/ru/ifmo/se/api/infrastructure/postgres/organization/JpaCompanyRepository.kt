package ru.ifmo.se.api.infrastructure.postgres.organization

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

interface JpaCompanyRepository :
    JpaRepository<CompanyEntity, UUID>,
    JpaSpecificationExecutor<CompanyEntity>
