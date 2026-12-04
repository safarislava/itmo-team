package ru.ifmo.se.api.infrastructure.storage

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.storage.StorageCleanupTarget
import ru.ifmo.se.api.domain.task.TestRepository
import java.time.Instant

@Component
class S3TestCleanupTarget(
    private val cleaner: S3FileStorageCleaner,
    private val testRepository: TestRepository,
) : StorageCleanupTarget {
    override fun cleanup(olderThan: Instant) =
        cleaner.cleanupPrefix(
            prefix = S3TestStorage.PREFIX,
            olderThan = olderThan,
            findExistingKeys = testRepository::findExistingS3Keys,
        )
}
