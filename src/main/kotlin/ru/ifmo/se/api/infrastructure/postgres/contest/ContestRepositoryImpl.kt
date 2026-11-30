package ru.ifmo.se.api.infrastructure.postgres.contest

import jakarta.persistence.criteria.JoinType
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.Contest
import ru.ifmo.se.api.domain.contest.ContestFilter
import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.contest.ContestRepository
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.task.TaskId
import ru.ifmo.se.api.domain.vacancy.VacancyId
import ru.ifmo.se.api.infrastructure.postgres.common.toPageRequest
import ru.ifmo.se.api.infrastructure.postgres.common.toPageResult
import ru.ifmo.se.api.infrastructure.postgres.organization.CompanyEntity
import ru.ifmo.se.api.infrastructure.postgres.organization.TeamEntity
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import ru.ifmo.se.api.infrastructure.postgres.vacancy.JpaVacancyRepository
import ru.ifmo.se.api.infrastructure.postgres.vacancy.VacancyEntity
import java.time.Instant
import java.util.UUID

@Repository
class ContestRepositoryImpl(
    private val repo: JpaContestRepository,
    private val vacancyRepo: JpaVacancyRepository,
    private val mapper: ContestEntityMapper,
) : ContestRepository {
    override fun findById(id: ContestId): Contest? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun findCompanyIdsByContestId(contestId: ContestId): Set<CompanyId> =
        vacancyRepo
            .findCompanyIdsByContestId(contestId.value)
            .map { CompanyId(it) }
            .toSet()

    override fun findAll(
        filter: ContestFilter,
        pageQuery: PageQuery,
    ): PageResult<Contest> {
        val specification =
            Specification<ContestEntity> { root, query, cb ->
                query.distinct(true)
                val predicates =
                    buildList {
                        filter.dateFrom?.let { add(cb.greaterThanOrEqualTo(root.get("scheduledTime"), it)) }
                        filter.dateTo?.let { add(cb.lessThanOrEqualTo(root.get("scheduledTime"), it)) }
                        filter.vacancyId?.let { vacId ->
                            val vacancies = root.join<ContestEntity, VacancyEntity>("vacancies", JoinType.INNER)
                            add(cb.equal(vacancies.get<UUID>("id"), vacId.value))
                        }
                        filter.participantId?.let { partId ->
                            val participants = root.join<ContestEntity, PersonEntity>("participants", JoinType.INNER)
                            add(cb.equal(participants.get<UUID>("id"), partId.value))
                        }
                        filter.companyId?.let { compId ->
                            val vacancies = root.join<ContestEntity, VacancyEntity>("vacancies", JoinType.INNER)
                            add(
                                cb.equal(
                                    vacancies
                                        .get<TeamEntity>("team")
                                        .get<CompanyEntity>("company")
                                        .get<UUID>("id"),
                                    compId.value,
                                ),
                            )
                        }
                    }
                cb.and(*predicates.toTypedArray())
            }

        val pageable = pageQuery.toPageRequest("scheduledTime")
        return repo.findAll(specification, pageable).toPageResult(mapper::toDomain)
    }

    @Transactional
    override fun save(contest: Contest): Contest {
        val entity = mapper.toEntity(contest)
        repo.findById(contest.id.value).ifPresent { existing ->
            entity.tasks = existing.tasks
            entity.vacancies = existing.vacancies
            entity.participants = existing.participants
        }
        return mapper.toDomain(repo.save(entity))
    }

    override fun delete(id: ContestId) = repo.deleteById(id.value)

    override fun isCandidateParticipantOfRunningContestWithTask(
        candidateId: PersonId,
        taskId: TaskId,
        now: Instant,
    ): Boolean {
        val contests = repo.findByParticipantsIdAndTasksId(candidateId.value, taskId.value)
        return contests.any { it.scheduledTime <= now && now <= it.scheduledTime.plus(it.duration) }
    }

    @Transactional(readOnly = true)
    override fun isParticipant(
        contestId: ContestId,
        candidateId: PersonId,
    ): Boolean =
        repo
            .findById(contestId.value)
            .map { contest -> contest.participants.any { it.id == candidateId.value } }
            .orElse(false)

    override fun findByVacancyId(vacancyId: VacancyId): List<Contest> =
        repo.findAllByVacanciesIdOrderByScheduledTimeAsc(vacancyId.value).map(mapper::toDomain)

    @Transactional
    override fun addParticipant(
        contestId: ContestId,
        personId: PersonId,
    ) {
        repo.addParticipant(contestId.value, personId.value)
    }
}
