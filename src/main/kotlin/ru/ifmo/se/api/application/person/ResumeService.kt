package ru.ifmo.se.api.application.person

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.Resume
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.person.ResumeLockedException
import ru.ifmo.se.api.domain.person.ResumeNotFoundException
import ru.ifmo.se.api.domain.person.ResumeRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus

@Service
class ResumeService(
    private val resumeRepository: ResumeRepository,
    private val resumeStorage: ResumeStorage,
    private val resumePolicy: ResumePolicy,
    private val applicationRepository: ApplicationRepository,
) {
    @WriteDataAccess
    @Transactional
    fun uploadResume(
        currentPerson: Person,
        command: UploadResumeCommand,
    ): Resume {
        val s3key = resumeStorage.store(command.filename, command.bytes)
        val resume =
            Resume(
                id = ResumeId.generate(),
                candidateId = currentPerson.id,
                s3key = s3key,
                filename = command.filename,
            )
        return resumeRepository.save(resume)
    }

    @WriteDataAccess
    @Transactional
    fun updateResume(
        currentPerson: Person,
        resumeId: ResumeId,
        command: UploadResumeCommand,
    ): Resume {
        val resume = resumeRepository.findById(resumeId) ?: throw ResumeNotFoundException()
        resumePolicy.checkCanUpdate(currentPerson, resume)

        val applications = applicationRepository.findAllByResumeId(resumeId)
        val isLocked = applications.any { app -> app.status != ApplicationStatus.NEW }
        if (isLocked) {
            throw ResumeLockedException()
        }

        val newS3Key = resumeStorage.store(command.filename, command.bytes)
        try {
            resumeStorage.delete(resume.s3key)
        } catch (_: Exception) {
            // best-effort cleanup of previous file
        }

        val updated =
            resume.copy(
                s3key = newS3Key,
                filename = command.filename,
            )
        return resumeRepository.save(updated)
    }

    @ReadOnlyDataAccess
    fun getResume(
        currentPerson: Person,
        resumeId: ResumeId,
    ): Resume {
        val resume = resumeRepository.findById(resumeId) ?: throw ResumeNotFoundException()
        resumePolicy.checkCanAccess(currentPerson, resume)
        return resume
    }

    @ReadOnlyDataAccess
    fun downloadResume(
        currentPerson: Person,
        resumeId: ResumeId,
    ): Pair<Resume, ByteArray> {
        val resume = resumeRepository.findById(resumeId) ?: throw ResumeNotFoundException()
        resumePolicy.checkCanAccess(currentPerson, resume)
        val bytes = resumeStorage.load(resume.s3key)
        return resume to bytes
    }
}
