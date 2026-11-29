package ru.ifmo.se.api.presentation.analytics

import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import ru.ifmo.se.api.application.analytics.HiringAnalyticsService
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.infrastructure.security.annotation.RequiresRole
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@Validated
@RestController
@RequestMapping("/api/analytics/hiring")
class HiringAnalyticsController(
    private val hiringAnalyticsService: HiringAnalyticsService,
    private val analyticsResponseMapper: AnalyticsResponseMapper,
) {
    @GetMapping
    @RequiresRole(PersonRole.MANAGER)
    fun getHiringStatistics(
        @AuthenticationPrincipal currentPerson: Person,
        @RequestParam from: LocalDate,
        @RequestParam to: LocalDate,
        @RequestParam(required = false) teamId: UUID?,
    ): ResponseEntity<HiringStatisticsResponse> {
        val tomorrow = LocalDate.now(ZONE_MOSCOW).plusDays(1)
        val (effectiveFrom, effectiveTo) =
            if (!from.isBefore(to)) {
                from to to
            } else {
                minOf(from, tomorrow) to minOf(to, tomorrow)
            }
        val stats =
            hiringAnalyticsService.getHiringStatistics(
                caller = currentPerson,
                from = effectiveFrom,
                to = effectiveTo,
                teamId = teamId?.let { TeamId(it) },
            )
        return ResponseEntity.ok(analyticsResponseMapper.toResponse(stats))
    }

    companion object {
        private val ZONE_MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
    }
}
