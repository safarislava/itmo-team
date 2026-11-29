package ru.ifmo.se.api.presentation.common

import ru.ifmo.se.api.domain.common.SortDirection

fun String.toSortDirectionOrNull(): SortDirection? =
    when (trim().lowercase()) {
        "asc" -> SortDirection.ASC
        "desc" -> SortDirection.DESC
        else -> null
    }
