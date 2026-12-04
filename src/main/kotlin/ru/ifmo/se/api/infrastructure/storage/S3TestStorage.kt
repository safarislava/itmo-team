package ru.ifmo.se.api.infrastructure.storage

import org.springframework.stereotype.Service
import ru.ifmo.se.api.application.task.TestStorage
import ru.ifmo.se.api.application.task.TestStorageKeys
import ru.ifmo.se.api.domain.common.uuidV7
import ru.ifmo.se.api.domain.task.TestId

@Service
class S3TestStorage(
    private val s3FileStorage: S3FileStorage,
) : TestStorage {
    override fun save(
        testId: TestId,
        input: String,
        output: String,
    ): TestStorageKeys {
        val version = uuidV7()
        val inputKey = "$PREFIX${testId.value}_$version.in"
        val outputKey = "$PREFIX${testId.value}_$version.out"
        s3FileStorage.storeWithKey(inputKey, input.toByteArray(Charsets.UTF_8))
        s3FileStorage.storeWithKey(outputKey, output.toByteArray(Charsets.UTF_8))
        return TestStorageKeys(inputKey, outputKey)
    }

    override fun loadInput(inputKey: String): String = s3FileStorage.load(inputKey).toString(Charsets.UTF_8)

    override fun loadOutput(outputKey: String): String = s3FileStorage.load(outputKey).toString(Charsets.UTF_8)

    internal companion object {
        const val PREFIX = "tests/"
    }
}
