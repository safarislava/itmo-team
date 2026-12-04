package ru.ifmo.se.api.domain.task

interface TestRepository {
    fun findById(id: TestId): Test?

    fun findByTaskId(taskId: TaskId): List<Test>

    fun findVisibleByTaskId(taskId: TaskId): List<Test>

    fun save(test: Test): Test

    fun saveAll(tests: List<Test>): List<Test>

    fun delete(id: TestId)

    fun deleteAll(ids: List<TestId>)

    fun deleteAllByTaskId(taskId: TaskId)

    fun findExistingS3Keys(keys: Collection<String>): Set<String>
}
