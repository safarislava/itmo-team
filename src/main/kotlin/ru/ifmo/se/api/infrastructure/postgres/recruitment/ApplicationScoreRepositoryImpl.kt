package ru.ifmo.se.api.infrastructure.postgres.recruitment

import jakarta.persistence.EntityManager
import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.LeaderboardEntry
import ru.ifmo.se.api.domain.contest.LeaderboardFilter
import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationScore
import ru.ifmo.se.api.domain.recruitment.ApplicationScoreRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyId
import java.util.UUID
import kotlin.math.ceil

@Repository
class ApplicationScoreRepositoryImpl(
    private val repo: JpaApplicationScoreRepository,
    private val mapper: ApplicationScoreEntityMapper,
    private val entityManager: EntityManager,
) : ApplicationScoreRepository {
    override fun findByApplicationId(applicationId: ApplicationId): ApplicationScore? =
        repo.findByApplicationId(applicationId.value)?.let(mapper::toDomain)

    override fun getLeaderboard(
        filter: LeaderboardFilter,
        pageQuery: PageQuery,
    ): PageResult<LeaderboardEntry> {
        val params =
            mutableMapOf<String, Any>(
                "vacancyId" to filter.vacancyId.value,
                "motivationWeight" to filter.motivationWeight,
                "softSkillsWeight" to filter.softSkillsWeight,
                "petProjectsWeight" to filter.petProjectsWeight,
                "jobExpWeight" to filter.jobExpWeight,
                "hardSkillsWeight" to filter.hardSkillsWeight,
                "workFormatWeight" to filter.workFormatWeight,
                "contestWeight" to filter.contestWeight,
                "aiWeight" to filter.aiWeight,
            )

        val whereConditions =
            buildList {
                filter.status?.let {
                    add("l.status = :status")
                    params["status"] = it.name
                }
                filter.minScore?.let {
                    add("l.score >= :minScore")
                    params["minScore"] = it
                }
                filter.skillIds?.takeIf { it.isNotEmpty() }?.forEachIndexed { index, skillId ->
                    val paramName = "skillId$index"
                    add("array_position(f.skill_ids, :$paramName) IS NOT NULL")
                    params[paramName] = skillId.value
                }
            }.takeIf { it.isNotEmpty() }?.joinToString(" AND ", prefix = "WHERE ") ?: ""

        val fromClause =
            """
            FROM get_candidate_leaderboard(
                :vacancyId, :motivationWeight, :softSkillsWeight, :petProjectsWeight,
                :jobExpWeight, :hardSkillsWeight, :workFormatWeight, :contestWeight, :aiWeight
            ) l
            JOIN application a ON l.application_id = a.application_id
            JOIN form f ON a.form_id = f.form_id
            """.trimIndent()

        val totalElements =
            (
                query("SELECT COUNT(*) $fromClause $whereConditions", params)
                    .singleResult as Number
            ).toLong()

        if (totalElements == 0L) {
            return PageResult.empty(pageQuery.pageNumber)
        }

        val rows =
            query(
                "SELECT l.* $fromClause $whereConditions ORDER BY l.score DESC, l.application_id ASC LIMIT :limit OFFSET :offset",
                params +
                    mapOf(
                        "limit" to pageQuery.pageSize,
                        "offset" to pageQuery.pageNumber * pageQuery.pageSize,
                    ),
            ).resultList

        val items = rows.map { toEntry(unwrapRow(it)) }

        return PageResult(
            items = items,
            totalElements = totalElements,
            pageNumber = pageQuery.pageNumber,
            totalPages = ceil(totalElements.toDouble() / pageQuery.pageSize).toInt(),
        )
    }

    private fun query(
        sql: String,
        params: Map<String, Any>,
    ) = entityManager.createNativeQuery(sql).apply {
        params.forEach { (k, v) -> setParameter(k, v) }
    }

    private fun unwrapRow(item: Any?): Array<Any?> =
        when (item) {
            is Array<*> -> {
                @Suppress("UNCHECKED_CAST")
                item as Array<Any?>
            }

            is List<*> -> {
                item.toTypedArray()
            }

            else -> {
                arrayOf(item)
            }
        }

    private fun toEntry(row: Array<Any?>): LeaderboardEntry {
        val appId = toUUID(row[0]!!)
        return LeaderboardEntry(
            applicationId = ApplicationId(appId),
            candidateId = PersonId(toUUID(row[1]!!)),
            candidateName = row[2] as String,
            vacancyId = VacancyId(toUUID(row[3]!!)),
            resumeId = ResumeId(toUUID(row[4]!!)),
            formId = FormId(toUUID(row[5]!!)),
            status = ApplicationStatus.valueOf(row[6] as String),
            scoreMetrics =
                (row[7] as? Number)?.let {
                    ApplicationScore(
                        applicationId = ApplicationId(appId),
                        motivation = it.toShort(),
                        softSkills = (row[8] as Number).toShort(),
                        petProjects = (row[9] as Number).toShort(),
                        jobExp = (row[10] as Number).toShort(),
                        hardSkills = (row[11] as Number).toShort(),
                        workFormat = (row[12] as Number).toShort(),
                    )
                },
            score = (row[13] as? Number)?.toDouble() ?: 0.0,
        )
    }

    private fun toUUID(value: Any): UUID =
        when (value) {
            is UUID -> value
            is String -> UUID.fromString(value)
            else -> UUID.fromString(value.toString())
        }
}
