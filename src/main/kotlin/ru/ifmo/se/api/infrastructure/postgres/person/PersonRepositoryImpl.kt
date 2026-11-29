package ru.ifmo.se.api.infrastructure.postgres.person

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonFilter
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.infrastructure.postgres.common.toPageRequest
import ru.ifmo.se.api.infrastructure.postgres.common.toPageResult
import java.util.UUID

@Repository
class PersonRepositoryImpl(
    private val repo: JpaPersonRepository,
    private val mapper: PersonEntityMapper,
) : PersonRepository {
    override fun findById(id: PersonId): Person? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun findAllById(ids: Iterable<PersonId>): List<Person> =
        ids.map { it.value }.takeIf { it.isNotEmpty() }?.let { repo.findAllById(it).map(mapper::toDomain) } ?: emptyList()

    override fun save(person: Person): Person = mapper.toDomain(repo.save(mapper.toEntity(person)))

    override fun delete(person: Person) {
        repo.deleteById(person.id.value)
    }

    override fun deleteById(id: PersonId): Boolean =
        if (repo.existsById(id.value)) {
            repo.deleteById(id.value)
            true
        } else {
            false
        }

    override fun findByEmail(email: String): Person? = repo.findByEmail(email).map(mapper::toDomain).orElse(null)

    override fun findAllByTeamId(teamId: TeamId): List<Person> = repo.findAllByTeamId(teamId.value).map(mapper::toDomain)

    override fun findAllByCompanyId(companyId: CompanyId): List<Person> = repo.findAllByCompanyId(companyId.value).map(mapper::toDomain)

    override fun findAllByRole(role: PersonRole): List<Person> = repo.findAllByRole(role).map(mapper::toDomain)

    override fun findByFilter(
        filter: PersonFilter,
        page: PageQuery,
    ): PageResult<Person> {
        val spec =
            Specification<PersonEntity> { root, _, cb ->
                val predicates = mutableListOf<Predicate>()

                filter.search?.takeIf { it.isNotBlank() }?.let { query ->
                    val pattern = "%${query.trim().lowercase()}%"
                    predicates.add(
                        cb.or(
                            cb.like(cb.lower(root.get("name")), pattern),
                            cb.like(cb.lower(root.get("email")), pattern),
                        ),
                    )
                }

                filter.role?.let {
                    predicates.add(cb.equal(root.get<PersonRole>("role"), it))
                }

                filter.companyId?.let {
                    predicates.add(cb.equal(root.get<UUID>("companyId"), it.value))
                }

                filter.teamId?.let {
                    predicates.add(cb.equal(root.get<UUID>("teamId"), it.value))
                }

                cb.and(*predicates.toTypedArray())
            }

        val pageable =
            page.toPageRequest {
                when (it) {
                    "email" -> "email"
                    "name" -> "name"
                    "role" -> "role"
                    else -> "id"
                }
            }
        return repo.findAll(spec, pageable).toPageResult(mapper::toDomain)
    }
}
