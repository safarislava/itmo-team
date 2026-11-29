package ru.ifmo.se.api.application.vacancy

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.contest.Contest
import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.contest.ContestNotFoundException
import ru.ifmo.se.api.domain.contest.ContestRepository
import ru.ifmo.se.api.domain.organization.TeamNotFoundException
import ru.ifmo.se.api.domain.organization.TeamRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.recruitment.ApplicationRepository
import ru.ifmo.se.api.domain.vacancy.VacancyContestAlreadyStartedException
import ru.ifmo.se.api.domain.vacancy.VacancyContestNotFoundException
import ru.ifmo.se.api.domain.vacancy.VacancyId
import ru.ifmo.se.api.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.api.domain.vacancy.VacancyRepository
import java.time.Instant

@Service
class VacancyContestService(
    private val vacancyRepository: VacancyRepository,
    private val contestRepository: ContestRepository,
    private val teamRepository: TeamRepository,
    private val applicationRepository: ApplicationRepository,
    private val vacancyContestPolicy: VacancyContestPolicy,
) {
    @ReadOnlyDataAccess
    fun listVacancyContests(
        caller: Person?,
        vacancyId: VacancyId,
    ): List<Contest> {
        val vacancy = vacancyRepository.findById(vacancyId) ?: throw VacancyNotFoundException()
        val team = teamRepository.findById(vacancy.teamId) ?: throw TeamNotFoundException()
        val isCandidateApplicant =
            caller?.let { applicationRepository.findByCandidateIdAndVacancyId(it.id, vacancyId) != null } ?: false

        vacancyContestPolicy.checkCanListContests(caller, team, isCandidateApplicant)
        return contestRepository.findByVacancyId(vacancyId)
    }

    @WriteDataAccess
    @Transactional
    fun attachContestToVacancy(
        caller: Person,
        vacancyId: VacancyId,
        contestId: ContestId,
    ) {
        val vacancy = vacancyRepository.findById(vacancyId) ?: throw VacancyNotFoundException()
        val team = teamRepository.findById(vacancy.teamId) ?: throw TeamNotFoundException()
        contestRepository.findById(contestId) ?: throw ContestNotFoundException()

        vacancyContestPolicy.checkCanAttachContest(caller, vacancy, team)

        vacancyRepository.attachContest(vacancyId, contestId)

        val applications = applicationRepository.findAllByVacancyId(vacancyId)
        applications.forEach { app ->
            contestRepository.addParticipant(contestId, app.candidateId)
        }
    }

    @WriteDataAccess
    @Transactional
    fun detachContestFromVacancy(
        caller: Person,
        vacancyId: VacancyId,
        contestId: ContestId,
    ) {
        val vacancy = vacancyRepository.findById(vacancyId) ?: throw VacancyNotFoundException()
        val team = teamRepository.findById(vacancy.teamId) ?: throw TeamNotFoundException()
        val contest = contestRepository.findById(contestId) ?: throw ContestNotFoundException()

        if (!vacancyRepository.isContestAttached(vacancyId, contestId)) {
            throw VacancyContestNotFoundException()
        }

        if (contest.scheduledTime <= Instant.now()) {
            throw VacancyContestAlreadyStartedException()
        }

        vacancyContestPolicy.checkCanDetachContest(caller, team)
        vacancyRepository.detachContest(vacancyId, contestId)
    }
}
