package ru.ifmo.se.api.presentation.analytics

data class ActivityMetricsResponse(
    val countOpenedPr: Int,
    val countClosedPr: Int,
    val countReviewedPr: Int,
    val countCommits: Int,
)
