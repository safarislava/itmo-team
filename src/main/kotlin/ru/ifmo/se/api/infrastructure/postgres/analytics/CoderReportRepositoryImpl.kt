package ru.ifmo.se.api.infrastructure.postgres.analytics

import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.analytics.CoderReport
import ru.ifmo.se.api.domain.analytics.CoderReportId
import ru.ifmo.se.api.domain.analytics.CoderReportRepository
import ru.ifmo.se.api.domain.person.PersonId
import java.time.LocalDate
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

@Repository
class CoderReportRepositoryImpl(
    private val jpaCoderReportRepository: JpaCoderReportRepository,
    private val coderReportEntityMapper: CoderReportEntityMapper,
) : CoderReportRepository {
    override fun findById(id: CoderReportId): CoderReport? =
        jpaCoderReportRepository.findById(id.value).getOrNull()?.let(coderReportEntityMapper::toDomain)

    override fun findMissingReportDatesBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<Pair<PersonId, LocalDate>> =
        jpaCoderReportRepository
            .findMissingReportDatesBetween(from, to)
            .map { PersonId(it.coderId) to it.reportDate }

    override fun save(report: CoderReport): CoderReport =
        coderReportEntityMapper.toDomain(
            jpaCoderReportRepository.upsert(
                id = report.id.value,
                coderId = report.coderId.value,
                countOpenedPr = report.metrics.countOpenedPr,
                countClosedPr = report.metrics.countClosedPr,
                countReviewedPr = report.metrics.countReviewedPr,
                countCommits = report.metrics.countCommits,
                reportDate = report.reportDate,
            ),
        )

    @Cacheable(
        value = ["coder_reports"],
        key = "#coderId + ':' + #from + ':' + #to",
    )
    override fun findByCoderIdAndReportDateBetween(
        coderId: PersonId,
        from: LocalDate,
        to: LocalDate,
    ): List<CoderReport> =
        jpaCoderReportRepository
            .findByCoderIdAndReportDateGreaterThanEqualAndReportDateLessThanEqualOrderByReportDateAsc(
                coderId.value,
                from,
                to,
            ).map(coderReportEntityMapper::toDomain)
}
