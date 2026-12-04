package ru.ifmo.se.api.infrastructure.storage

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.storage.StorageCleanupTarget
import ru.ifmo.se.api.domain.person.ResumeRepository
import java.time.Instant

@Component
class S3ResumeCleanupTarget(
    private val cleaner: S3FileStorageCleaner,
    private val resumeRepository: ResumeRepository,
) : StorageCleanupTarget {
    override fun cleanup(olderThan: Instant) =
        cleaner.cleanupPrefix(
            prefix = S3ResumeStorage.PREFIX,
            olderThan = olderThan,
            findExistingKeys = resumeRepository::findExistingS3Keys,
        )
}
