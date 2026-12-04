package com.jobtracker.controllers;

import com.jobtracker.dtos.InterviewDto;
import com.jobtracker.services.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @GetMapping
    public ResponseEntity<List<InterviewDto>> getAllInterviews() {
        return ResponseEntity.ok(interviewService.getAllInterviews());
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<InterviewDto>> getUpcomingInterviews() {
        return ResponseEntity.ok(interviewService.getUpcomingInterviews());
    }

    @GetMapping("/past")
    public ResponseEntity<List<InterviewDto>> getPastInterviews() {
        return ResponseEntity.ok(interviewService.getPastInterviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InterviewDto> getInterviewById(@PathVariable Long id) {
        return ResponseEntity.ok(interviewService.getInterviewById(id));
    }

    @PostMapping
    public ResponseEntity<InterviewDto> createInterview(@Valid @RequestBody InterviewDto interviewDto) {
        return ResponseEntity.ok(interviewService.createInterview(interviewDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InterviewDto> updateInterview(@PathVariable Long id, @Valid @RequestBody InterviewDto interviewDto) {
        return ResponseEntity.ok(interviewService.updateInterview(id, interviewDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInterview(@PathVariable Long id) {
        interviewService.deleteInterview(id);
        return ResponseEntity.noContent().build();
    }
}
