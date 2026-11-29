package ru.ifmo.se.api.infrastructure.postgres.organization

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.organization.Company
import ru.ifmo.se.api.domain.organization.CompanyId

@Component
class CompanyEntityMapper {
    fun toDomain(entity: CompanyEntity): Company =
        Company(
            id = CompanyId(entity.id),
            name = entity.name,
            creationDate = entity.creationDate,
        )

    fun toEntity(company: Company): CompanyEntity =
        CompanyEntity(
            id = company.id.value,
            name = company.name,
            creationDate = company.creationDate,
        )
}
