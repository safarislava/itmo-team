package ru.ifmo.se.api.presentation.common

import ru.ifmo.se.api.domain.common.PageResult

inline fun <T, R> PageResult<T>.toPageResponse(
    size: Int,
    transform: (T) -> R,
): PageResponse<R> =
    PageResponse(
        page = pageNumber,
        size = size,
        totalElements = totalElements,
        totalPages = totalPages,
        content = items.map(transform),
    )

fun <T> PageResult<T>.toPageResponse(size: Int): PageResponse<T> =
    PageResponse(
        page = pageNumber,
        size = size,
        totalElements = totalElements,
        totalPages = totalPages,
        content = items,
    )
