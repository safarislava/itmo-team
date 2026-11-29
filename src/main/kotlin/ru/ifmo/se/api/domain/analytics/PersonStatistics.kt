package ru.ifmo.se.api.domain.analytics

import ru.ifmo.se.api.domain.person.Person

data class PersonStatistics(
    val person: Person,
    val totals: ActivityMetrics,
    val points: List<ProductivityPoint>,
    val granularity: Granularity,
)
