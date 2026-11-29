package ru.ifmo.se.api.application.contest

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.Contest
import ru.ifmo.se.api.domain.contest.ContestAlreadyStartedException
import ru.ifmo.se.api.domain.contest.ContestFilter
import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.contest.ContestNotFoundException
import ru.ifmo.se.api.domain.contest.ContestRepository
import ru.ifmo.se.api.domain.person.Person
import java.time.Instant

@Service
class ContestService(
    private val contestRepository: ContestRepository,
    private val contestPolicy: ContestPolicy,
) {
    @ReadOnlyDataAccess
    fun getContests(
        caller: Person,
        pageQuery: PageQuery,
        filter: ContestFilter,
    ): PageResult<Contest> {
        val scopedFilter =
            contestPolicy.applyFilterScope(caller, filter) ?: return PageResult.empty(pageQuery.pageNumber)
        return contestRepository.findAll(scopedFilter, pageQuery)
    }

    @ReadOnlyDataAccess
    fun getContest(
        caller: Person,
        contestId: ContestId,
    ): Contest {
        val contest = contestRepository.findById(contestId) ?: throw ContestNotFoundException()
        val isParticipant = contestRepository.isParticipant(contestId, caller.id)
        val companyIds = contestRepository.findCompanyIdsByContestId(contestId)
        contestPolicy.checkCanView(caller, isParticipant, companyIds)
        return contest
    }

    @WriteDataAccess
    @Transactional
    fun createContest(
        caller: Person,
        command: CreateContestCommand,
    ): Contest {
        val contest =
            Contest(
                id = ContestId.generate(),
                name = command.name,
                scheduledTime = command.scheduledTime,
                duration = command.duration,
            )
        return contestRepository.save(contest)
    }

    @WriteDataAccess
    @Transactional
    fun updateContest(
        caller: Person,
        contestId: ContestId,
        command: UpdateContestCommand,
    ): Contest {
        val contest = contestRepository.findById(contestId) ?: throw ContestNotFoundException()
        val companyIds = contestRepository.findCompanyIdsByContestId(contestId)
        contestPolicy.checkCanModify(caller, companyIds)

        val now = Instant.now()
        if (!now.isBefore(contest.scheduledTime)) {
            throw ContestAlreadyStartedException()
        }

        val updated =
            contest.copy(
                name = command.name,
                scheduledTime = command.scheduledTime,
                duration = command.duration,
            )
        return contestRepository.save(updated)
    }

    @WriteDataAccess
    @Transactional
    fun deleteContest(
        caller: Person,
        contestId: ContestId,
    ) {
        val contest = contestRepository.findById(contestId) ?: throw ContestNotFoundException()
        val companyIds = contestRepository.findCompanyIdsByContestId(contestId)
        contestPolicy.checkCanModify(caller, companyIds)

        contestRepository.delete(contestId)
    }
}
