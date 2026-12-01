package ru.ifmo.se.api.infrastructure.postgres.recruitment

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.recruitment.Application
import ru.ifmo.se.api.domain.recruitment.ApplicationBadRequestException
import ru.ifmo.se.api.domain.recruitment.ApplicationContestResult
import ru.ifmo.se.api.domain.recruitment.ApplicationFilter
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyId
import ru.ifmo.se.api.infrastructure.postgres.common.toPageRequest
import ru.ifmo.se.api.infrastructure.postgres.common.toPageResult
import ru.ifmo.se.api.infrastructure.postgres.organization.TeamEntity
import ru.ifmo.se.api.infrastructure.postgres.person.JpaFormRepository
import ru.ifmo.se.api.infrastructure.postgres.person.JpaPersonRepository
import ru.ifmo.se.api.infrastructure.postgres.person.JpaResumeRepository
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import ru.ifmo.se.api.infrastructure.postgres.vacancy.JpaVacancyRepository
import ru.ifmo.se.api.infrastructure.postgres.vacancy.VacancyEntity
import java.util.UUID

@Repository
class ApplicationRepositoryImpl(
    private val repo: JpaApplicationRepository,
    private val mapper: ApplicationEntityMapper,
    private val personRepo: JpaPersonRepository,
    private val vacancyRepo: JpaVacancyRepository,
    private val resumeRepo: JpaResumeRepository,
    private val formRepo: JpaFormRepository,
) : ApplicationRepository {
    override fun findById(id: ApplicationId): Application? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun findByCandidateIdAndVacancyId(
        candidateId: PersonId,
        vacancyId: VacancyId,
    ): Application? = repo.findByCandidateIdAndVacancyId(candidateId.value, vacancyId.value)?.let(mapper::toDomain)

    override fun findAllByVacancyId(vacancyId: VacancyId): List<Application> =
        repo.findAllByVacancyId(vacancyId.value).map(mapper::toDomain)

    override fun findAllByResumeId(resumeId: ResumeId): List<Application> = repo.findAllByResumeId(resumeId.value).map(mapper::toDomain)

    override fun findAllByFormId(formId: FormId): List<Application> = repo.findAllByFormId(formId.value).map(mapper::toDomain)

    override fun findAll(
        filter: ApplicationFilter,
        pageQuery: PageQuery,
    ): PageResult<Application> {
        val specification =
            Specification<ApplicationEntity> { root, _, cb ->
                val predicates = mutableListOf<Predicate>()

                filter.vacancyId?.let {
                    predicates.add(cb.equal(root.get<VacancyEntity>("vacancy").get<UUID>("id"), it.value))
                }

                filter.candidateId?.let {
                    predicates.add(cb.equal(root.get<PersonEntity>("candidate").get<UUID>("id"), it.value))
                }

                filter.status?.let {
                    predicates.add(cb.equal(root.get<ApplicationStatus>("status"), it))
                }

                filter.teamId?.let {
                    predicates.add(
                        cb.equal(
                            root.get<VacancyEntity>("vacancy").get<TeamEntity>("team").get<UUID>("id"),
                            it.value,
                        ),
                    )
                }

                filter.companyId?.let {
                    predicates.add(
                        cb.equal(
                            root
                                .get<VacancyEntity>("vacancy")
                                .get<TeamEntity>("team")
                                .get<ru.ifmo.se.api.infrastructure.postgres.organization.CompanyEntity>("company")
                                .get<UUID>("id"),
                            it.value,
                        ),
                    )
                }

                cb.and(*predicates.toTypedArray())
            }

        val pageable = pageQuery.toPageRequest { if (it == "status") "status" else "id" }
        return repo.findAll(specification, pageable).toPageResult(mapper::toDomain)
    }

    override fun save(application: Application): Application {
        val existing = repo.findById(application.id.value).orElse(null)
        val entity =
            if (existing != null) {
                existing.status = application.status
                existing
            } else {
                val candidate =
                    personRepo.findById(application.candidateId.value).orElseThrow {
                        ApplicationBadRequestException("Candidate not found.")
                    }
                val vacancy =
                    vacancyRepo.findById(application.vacancyId.value).orElseThrow {
                        ApplicationBadRequestException("Vacancy not found.")
                    }
                val resume =
                    resumeRepo.findById(application.resumeId.value).orElseThrow {
                        ApplicationBadRequestException("Resume not found.")
                    }
                val form =
                    formRepo.findById(application.formId.value).orElseThrow {
                        ApplicationBadRequestException("Form not found.")
                    }

                ApplicationEntity(
                    id = application.id.value,
                    candidate = candidate,
                    vacancy = vacancy,
                    resume = resume,
                    form = form,
                    status = application.status,
                )
            }

        return mapper.toDomain(repo.save(entity))
    }

    override fun delete(application: Application) {
        repo.deleteById(application.id.value)
    }

    override fun findContestResults(
        vacancyId: VacancyId,
        candidateId: PersonId,
    ): List<ApplicationContestResult> =
        repo.findContestResults(vacancyId.value, candidateId.value).map {
            ApplicationContestResult(
                contestId = ContestId(it.contestId),
                contestName = it.contestName,
                totalTasks = it.totalTasks,
                tasksSolved = it.tasksSolved,
                submissionsCount = it.submissionsCount,
                aiScoreAverage = it.aiScoreAverage,
                score = it.score,
            )
        }
}
