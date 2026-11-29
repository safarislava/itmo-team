package ru.ifmo.se.api.application.organization

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.auth.RefreshTokenRepository
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.organization.Company
import ru.ifmo.se.api.domain.organization.CompanyFilter
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.CompanyNotFoundException
import ru.ifmo.se.api.domain.organization.CompanyRepository
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.person.PersonRole
import java.time.LocalDate

@Service
class CompanyService(
    private val companyRepository: CompanyRepository,
    private val personRepository: PersonRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    @ReadOnlyDataAccess
    fun getCompanies(
        filter: CompanyFilter,
        pageQuery: PageQuery,
    ): PageResult<Company> = companyRepository.findAll(filter, pageQuery)

    @ReadOnlyDataAccess
    fun getCompany(companyId: CompanyId): Company = companyRepository.findById(companyId) ?: throw CompanyNotFoundException()

    @WriteDataAccess
    @Transactional
    fun createCompany(command: CreateCompanyCommand): Company {
        val company =
            Company(
                id = CompanyId.generate(),
                name = command.name.trim(),
                creationDate = LocalDate.now(),
            )
        return companyRepository.save(company)
    }

    @WriteDataAccess
    @Transactional
    fun updateCompany(
        companyId: CompanyId,
        command: UpdateCompanyCommand,
    ): Company {
        val target = companyRepository.findById(companyId) ?: throw CompanyNotFoundException()
        val updated = target.copy(name = command.name.trim())
        return companyRepository.save(updated)
    }

    @WriteDataAccess
    @Transactional
    fun deleteCompany(companyId: CompanyId) {
        val target = companyRepository.findById(companyId) ?: throw CompanyNotFoundException()

        val employees = personRepository.findAllByCompanyId(companyId)
        employees.forEach { employee ->
            refreshTokenRepository.revokeAllByPersonId(employee.id)
            personRepository.save(
                employee.copy(
                    role = PersonRole.CANDIDATE,
                    companyId = null,
                    teamId = null,
                ),
            )
        }

        companyRepository.delete(target)
    }
}
