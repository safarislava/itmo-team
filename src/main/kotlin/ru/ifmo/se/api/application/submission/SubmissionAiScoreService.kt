package ru.ifmo.se.api.application.submission

import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.submission.SubmissionId
import ru.ifmo.se.api.domain.submission.SubmissionRepository

@Service
@WriteDataAccess
class SubmissionAiScoreService(
    private val aiCodeDetector: AiCodeDetector,
    private val submissionRepository: SubmissionRepository,
) {
    @Async
    fun checkAndSaveAiScore(
        submissionId: SubmissionId,
        sourceCode: String,
        languageName: String,
    ) {
        runCatching {
            aiCodeDetector.detect(sourceCode, languageName)?.let {
                submissionRepository.updateAiScore(submissionId, it)
            }
        }
    }
}
