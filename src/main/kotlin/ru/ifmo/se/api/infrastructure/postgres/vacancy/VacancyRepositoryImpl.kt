package ru.ifmo.se.api.infrastructure.postgres.vacancy

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.vacancy.Vacancy
import ru.ifmo.se.api.domain.vacancy.VacancyFilter
import ru.ifmo.se.api.domain.vacancy.VacancyId
import ru.ifmo.se.api.domain.vacancy.VacancyRepository
import ru.ifmo.se.api.domain.vacancy.VacancyStatus
import ru.ifmo.se.api.domain.vacancy.VacancySummary
import ru.ifmo.se.api.infrastructure.postgres.common.toPageRequest
import ru.ifmo.se.api.infrastructure.postgres.common.toPageResult
import ru.ifmo.se.api.infrastructure.postgres.organization.CompanyEntity
import ru.ifmo.se.api.infrastructure.postgres.organization.TeamEntity
import java.util.UUID

@Repository
class VacancyRepositoryImpl(
    private val repo: JpaVacancyRepository,
    private val mapper: VacancyEntityMapper,
) : VacancyRepository {
    override fun findById(id: VacancyId): Vacancy? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun findAllById(ids: Iterable<VacancyId>): List<Vacancy> =
        ids.map { it.value }.takeIf { it.isNotEmpty() }?.let { repo.findAllById(it).map(mapper::toDomain) } ?: emptyList()

    override fun findAllSummaries(
        filter: VacancyFilter,
        pageQuery: PageQuery,
    ): PageResult<VacancySummary> {
        val spec = buildSpecification(filter)
        val pageable = toPageable(pageQuery)
        val page = repo.findAll(spec, pageable)
        return page.toPageResult { entity ->
            VacancySummary(
                id = VacancyId(entity.id),
                title = entity.title,
                city = entity.city,
                salary = entity.salary,
                status = entity.status,
                createdAt = entity.createdAt,
                companyId = CompanyId(entity.team.company.id),
                companyName = entity.team.company.name,
            )
        }
    }

    private fun toPageable(pageQuery: PageQuery) =
        pageQuery.toPageRequest {
            when (it) {
                "id" -> "id"
                "title" -> "title"
                "salary" -> "salary"
                else -> "createdAt"
            }
        }

    private fun buildSpecification(filter: VacancyFilter): Specification<VacancyEntity> =
        Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            filter.search?.takeIf { it.isNotBlank() }?.let { query ->
                val pattern = "%${query.trim().lowercase()}%"
                predicates.add(cb.like(cb.lower(root.get("title")), pattern))
            }

            filter.city?.takeIf { it.isNotBlank() }?.let { city ->
                predicates.add(cb.equal(root.get<String>("city"), city.trim()))
            }

            filter.minSalary?.let { minSalary ->
                predicates.add(cb.greaterThanOrEqualTo(root.get("salary"), minSalary))
            }

            filter.status?.let { status ->
                predicates.add(cb.equal(root.get<VacancyStatus>("status"), status))
            }

            filter.teamId?.let { teamId ->
                predicates.add(cb.equal(root.get<TeamEntity>("team").get<UUID>("id"), teamId.value))
            }

            filter.companyId?.let { companyId ->
                predicates.add(
                    cb.equal(
                        root.get<TeamEntity>("team").get<CompanyEntity>("company").get<UUID>("id"),
                        companyId.value,
                    ),
                )
            }

            filter.skillIds?.takeIf { it.isNotEmpty() }?.forEach { skillId ->
                predicates.add(
                    cb.isNotNull(
                        cb.function(
                            "array_position",
                            Int::class.javaObjectType,
                            root.get<List<UUID>>("skillIds"),
                            cb.literal(skillId.value),
                        ),
                    ),
                )
            }

            if (predicates.isEmpty()) cb.conjunction() else cb.and(*predicates.toTypedArray())
        }

    @Transactional
    override fun save(vacancy: Vacancy): Vacancy {
        val entity = mapper.toEntity(vacancy)
        repo.findById(vacancy.id.value).ifPresent { existing ->
            entity.contests = existing.contests
        }
        return mapper.toDomain(repo.save(entity))
    }

    @Transactional
    override fun delete(id: VacancyId) = repo.deleteById(id.value)

    @Transactional
    override fun attachContest(
        vacancyId: VacancyId,
        contestId: ContestId,
    ) = repo.attachContest(vacancyId.value, contestId.value)

    @Transactional
    override fun detachContest(
        vacancyId: VacancyId,
        contestId: ContestId,
    ) = repo.detachContest(vacancyId.value, contestId.value)

    override fun isContestAttached(
        vacancyId: VacancyId,
        contestId: ContestId,
    ): Boolean = repo.isContestAttached(vacancyId.value, contestId.value)

    override fun countContests(vacancyId: VacancyId): Long = repo.countContestsByVacancyId(vacancyId.value)
}
