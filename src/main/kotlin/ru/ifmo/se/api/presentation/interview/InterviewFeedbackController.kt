package ru.ifmo.se.api.presentation.interview

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.ifmo.se.api.application.interview.InterviewFeedbackService
import ru.ifmo.se.api.application.interview.SaveInterviewFeedbackCommand
import ru.ifmo.se.api.domain.interview.InterviewId
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.infrastructure.security.annotation.RequiresRole
import java.util.UUID

@Validated
@RestController
@RequestMapping("/api/interviews")
class InterviewFeedbackController(
    private val interviewFeedbackService: InterviewFeedbackService,
    private val interviewFeedbackResponseMapper: InterviewFeedbackResponseMapper,
) {
    @GetMapping("/{interviewId}/feedback")
    @RequiresRole(
        PersonRole.HR,
        PersonRole.TEAM_LEAD,
        PersonRole.MANAGER,
        PersonRole.ADMIN,
    )
    fun getInterviewFeedback(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
    ): ResponseEntity<InterviewFeedbackResponse> {
        val feedback = interviewFeedbackService.getInterviewFeedback(currentPerson, InterviewId(interviewId))
        return ResponseEntity.ok(interviewFeedbackResponseMapper.toResponse(feedback))
    }

    @PutMapping("/{interviewId}/feedback")
    @RequiresRole(PersonRole.TEAM_LEAD, PersonRole.ADMIN)
    fun saveInterviewFeedback(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
        @Valid @RequestBody request: InterviewFeedbackRequest,
    ): ResponseEntity<InterviewFeedbackResponse> {
        val command =
            SaveInterviewFeedbackCommand(
                review = request.review,
                score = request.score,
                decision = request.decision,
            )
        val saved = interviewFeedbackService.saveInterviewFeedback(currentPerson, InterviewId(interviewId), command)
        return ResponseEntity.ok(interviewFeedbackResponseMapper.toResponse(saved))
    }
}
