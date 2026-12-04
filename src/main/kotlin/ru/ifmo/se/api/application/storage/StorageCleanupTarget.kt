package ru.ifmo.se.api.application.storage

import java.time.Instant

interface StorageCleanupTarget {
    fun cleanup(olderThan: Instant)
}
