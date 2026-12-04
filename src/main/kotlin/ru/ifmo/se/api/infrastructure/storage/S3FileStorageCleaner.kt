package ru.ifmo.se.api.infrastructure.storage

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.Delete
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request
import software.amazon.awssdk.services.s3.model.ObjectIdentifier
import java.time.Instant

@Service
class S3FileStorageCleaner(
    private val s3Client: S3Client,
    private val properties: StorageGarbageCollectionProperties,
    @Value("\${storage.s3.bucket}")
    private val bucket: String,
) {
    fun cleanupPrefix(
        prefix: String,
        olderThan: Instant,
        findExistingKeys: (Collection<String>) -> Set<String>,
    ) {
        mark(prefix, olderThan, findExistingKeys).forEach(::sweep)
    }

    private fun mark(
        prefix: String,
        olderThan: Instant,
        findExistingKeys: (Collection<String>) -> Set<String>,
    ): Sequence<List<String>> =
        sequence {
            var continuationToken: String? = null

            do {
                val request =
                    ListObjectsV2Request
                        .builder()
                        .bucket(bucket)
                        .prefix(prefix)
                        .maxKeys(properties.batchSize)
                        .apply { continuationToken?.let { continuationToken(it) } }
                        .build()

                val response = s3Client.listObjectsV2(request)
                val candidates =
                    response.contents().mapNotNull { obj ->
                        val key = obj.key() ?: return@mapNotNull null
                        val lastModified = obj.lastModified() ?: return@mapNotNull null
                        key.takeIf { lastModified.isBefore(olderThan) }
                    }

                if (candidates.isNotEmpty()) {
                    val existingKeys = findExistingKeys(candidates)
                    val unreferencedKeys = candidates.filterNot { it in existingKeys }
                    if (unreferencedKeys.isNotEmpty()) {
                        yield(unreferencedKeys)
                    }
                }

                continuationToken = response.nextContinuationToken().takeIf { response.isTruncated == true }
            } while (continuationToken != null)
        }

    private fun sweep(keys: Collection<String>) {
        if (keys.isEmpty()) return

        keys.chunked(MAX_DELETE_BATCH_SIZE).forEach { batch ->
            val identifiers = batch.map { ObjectIdentifier.builder().key(it).build() }
            val request =
                DeleteObjectsRequest
                    .builder()
                    .bucket(bucket)
                    .delete(Delete.builder().objects(identifiers).build())
                    .build()

            s3Client.deleteObjects(request)
        }
    }

    private companion object {
        private const val MAX_DELETE_BATCH_SIZE = 1000
    }
}
