package ru.ifmo.se.api.infrastructure.postgres.analytics

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.analytics.ActivityMetrics
import ru.ifmo.se.api.domain.analytics.CoderReport
import ru.ifmo.se.api.domain.analytics.CoderReportId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.infrastructure.postgres.person.JpaPersonRepository

@Component
class CoderReportEntityMapper(
    private val jpaPersonRepository: JpaPersonRepository,
) {
    fun toDomain(entity: CoderReportEntity): CoderReport =
        CoderReport(
            id = CoderReportId(entity.id),
            coderId = PersonId(entity.coder.id),
            metrics =
                ActivityMetrics(
                    countOpenedPr = entity.countOpenedPr,
                    countClosedPr = entity.countClosedPr,
                    countReviewedPr = entity.countReviewedPr,
                    countCommits = entity.countCommits,
                ),
            reportDate = entity.reportDate,
        )

    fun toEntity(domain: CoderReport): CoderReportEntity =
        CoderReportEntity(
            id = domain.id.value,
            coder = jpaPersonRepository.getReferenceById(domain.coderId.value),
            countOpenedPr = domain.metrics.countOpenedPr,
            countClosedPr = domain.metrics.countClosedPr,
            countReviewedPr = domain.metrics.countReviewedPr,
            countCommits = domain.metrics.countCommits,
            reportDate = domain.reportDate,
        )
}
