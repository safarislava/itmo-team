package ru.ifmo.se.api.infrastructure.storage

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.storage.StorageCleanupTarget
import ru.ifmo.se.api.domain.submission.SubmissionRepository
import java.time.Instant

@Component
class S3SubmissionCleanupTarget(
    private val cleaner: S3FileStorageCleaner,
    private val submissionRepository: SubmissionRepository,
) : StorageCleanupTarget {
    override fun cleanup(olderThan: Instant) =
        cleaner.cleanupPrefix(
            prefix = S3SubmissionStorage.PREFIX,
            olderThan = olderThan,
            findExistingKeys = submissionRepository::findExistingS3Keys,
        )
}
