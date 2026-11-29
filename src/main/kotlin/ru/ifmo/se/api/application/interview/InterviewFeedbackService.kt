package ru.ifmo.se.api.application.interview

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.interview.InterviewBadRequestException
import ru.ifmo.se.api.domain.interview.InterviewDecision
import ru.ifmo.se.api.domain.interview.InterviewFeedback
import ru.ifmo.se.api.domain.interview.InterviewFeedbackId
import ru.ifmo.se.api.domain.interview.InterviewFeedbackNotFoundException
import ru.ifmo.se.api.domain.interview.InterviewFeedbackRepository
import ru.ifmo.se.api.domain.interview.InterviewId
import ru.ifmo.se.api.domain.interview.InterviewNotFoundException
import ru.ifmo.se.api.domain.interview.InterviewRepository
import ru.ifmo.se.api.domain.interview.InterviewStatus
import ru.ifmo.se.api.domain.organization.TeamNotFoundException
import ru.ifmo.se.api.domain.organization.TeamRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.recruitment.ApplicationNotFoundException
import ru.ifmo.se.api.domain.recruitment.ApplicationRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.api.domain.vacancy.VacancyRepository

@Service
class InterviewFeedbackService(
    private val interviewRepository: InterviewRepository,
    private val interviewFeedbackRepository: InterviewFeedbackRepository,
    private val applicationRepository: ApplicationRepository,
    private val vacancyRepository: VacancyRepository,
    private val teamRepository: TeamRepository,
    private val interviewFeedbackPolicy: InterviewFeedbackPolicy,
) {
    @ReadOnlyDataAccess
    fun getInterviewFeedback(
        currentPerson: Person,
        interviewId: InterviewId,
    ): InterviewFeedback {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()

        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        interviewFeedbackPolicy.checkCanView(currentPerson, interview, vacancy, team)

        return interviewFeedbackRepository.findByInterviewId(interviewId)
            ?: throw InterviewFeedbackNotFoundException()
    }

    @WriteDataAccess
    @Transactional
    fun saveInterviewFeedback(
        currentPerson: Person,
        interviewId: InterviewId,
        command: SaveInterviewFeedbackCommand,
    ): InterviewFeedback {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        interviewFeedbackPolicy.checkCanSave(currentPerson, interview)

        if (interview.status != InterviewStatus.COMPLETED) {
            throw InterviewBadRequestException("Feedback can only be left for a completed interview.")
        }

        val application =
            applicationRepository.findByCandidateIdAndVacancyId(interview.candidateId, interview.vacancyId)
                ?: throw ApplicationNotFoundException()

        if (application.status == ApplicationStatus.OFFER) {
            throw InterviewBadRequestException("The application is already hired.")
        }

        val targetAppStatus =
            when (command.decision) {
                InterviewDecision.HIRE -> ApplicationStatus.OFFER
                InterviewDecision.NO_HIRE -> ApplicationStatus.REJECTED
                InterviewDecision.NEXT_STAGE -> ApplicationStatus.INTERVIEW
            }

        applicationRepository.save(application.copy(status = targetAppStatus))

        val feedbackDomain =
            InterviewFeedback(
                id = InterviewFeedbackId.generate(),
                interviewId = interviewId,
                review = command.review,
                score = command.score,
                decision = command.decision,
            )

        return interviewFeedbackRepository.save(feedbackDomain)
    }
}
