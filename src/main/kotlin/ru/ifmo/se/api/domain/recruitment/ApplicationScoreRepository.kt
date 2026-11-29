package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.LeaderboardEntry
import ru.ifmo.se.api.domain.contest.LeaderboardFilter

interface ApplicationScoreRepository {
    fun findByApplicationId(applicationId: ApplicationId): ApplicationScore?

    fun getLeaderboard(
        filter: LeaderboardFilter,
        pageQuery: PageQuery,
    ): PageResult<LeaderboardEntry>
}
