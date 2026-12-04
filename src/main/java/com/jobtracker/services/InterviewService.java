package com.jobtracker.services;

import com.jobtracker.dtos.InterviewDto;
import com.jobtracker.entities.Application;
import com.jobtracker.entities.Company;
import com.jobtracker.entities.Interview;
import com.jobtracker.entities.User;
import com.jobtracker.repositories.ApplicationRepository;
import com.jobtracker.repositories.CompanyRepository;
import com.jobtracker.repositories.InterviewRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;
    private final AuthService authService;

    public InterviewService(InterviewRepository interviewRepository,
                           ApplicationRepository applicationRepository,
                           CompanyRepository companyRepository,
                           AuthService authService) {
        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
        this.authService = authService;
    }

    public List<InterviewDto> getAllInterviews() {
        User user = authService.getCurrentUser();
        return interviewRepository.findByUser(user).stream()
                .map(InterviewDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<InterviewDto> getUpcomingInterviews() {
        User user = authService.getCurrentUser();
        return interviewRepository.findUpcomingInterviews(user, LocalDate.now()).stream()
                .map(InterviewDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<InterviewDto> getPastInterviews() {
        User user = authService.getCurrentUser();
        return interviewRepository.findPastScheduledInterviews(user, LocalDate.now()).stream()
                .map(InterviewDto::fromEntity)
                .collect(Collectors.toList());
    }

    public InterviewDto getInterviewById(Long id) {
        User user = authService.getCurrentUser();
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        if (!interview.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        return InterviewDto.fromEntity(interview);
    }

    public InterviewDto createInterview(InterviewDto interviewDto) {
        User user = authService.getCurrentUser();
        Interview interview = new Interview();
        interview.setUser(user);
        interview.setCompanyName(interviewDto.getCompanyName());
        interview.setPosition(interviewDto.getPosition());
        interview.setInterviewDate(interviewDto.getInterviewDate());
        interview.setInterviewTime(interviewDto.getInterviewTime());
        interview.setInterviewType(interviewDto.getInterviewType() != null ?
                Interview.InterviewType.valueOf(interviewDto.getInterviewType().toUpperCase()) : null);
        interview.setLocationOrLink(interviewDto.getLocationOrLink());
        interview.setRound(interviewDto.getRound());
        interview.setNotes(interviewDto.getNotes());
        interview.setStatus(Interview.InterviewStatus.SCHEDULED);

        if (interviewDto.getApplicationId() != null) {
            Application application = applicationRepository.findById(interviewDto.getApplicationId())
                    .orElse(null);
            if (application != null && application.getUser().getId().equals(user.getId())) {
                interview.setApplication(application);
            }
        }

        if (interviewDto.getCompanyId() != null) {
            Company company = companyRepository.findById(interviewDto.getCompanyId())
                    .orElse(null);
            if (company != null && company.getUser().getId().equals(user.getId())) {
                interview.setCompany(company);
            }
        }

        Interview savedInterview = interviewRepository.save(interview);
        return InterviewDto.fromEntity(savedInterview);
    }

    public InterviewDto updateInterview(Long id, InterviewDto interviewDto) {
        User user = authService.getCurrentUser();
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        if (!interview.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        interview.setCompanyName(interviewDto.getCompanyName());
        interview.setPosition(interviewDto.getPosition());
        interview.setInterviewDate(interviewDto.getInterviewDate());
        interview.setInterviewTime(interviewDto.getInterviewTime());
        interview.setInterviewType(interviewDto.getInterviewType() != null ?
                Interview.InterviewType.valueOf(interviewDto.getInterviewType().toUpperCase()) : null);
        interview.setLocationOrLink(interviewDto.getLocationOrLink());
        interview.setRound(interviewDto.getRound());
        interview.setNotes(interviewDto.getNotes());
        interview.setStatus(Interview.InterviewStatus.valueOf(interviewDto.getStatus().toUpperCase()));

        if (interviewDto.getApplicationId() != null) {
            Application application = applicationRepository.findById(interviewDto.getApplicationId())
                    .orElse(null);
            if (application != null && application.getUser().getId().equals(user.getId())) {
                interview.setApplication(application);
            }
        } else {
            interview.setApplication(null);
        }

        if (interviewDto.getCompanyId() != null) {
            Company company = companyRepository.findById(interviewDto.getCompanyId())
                    .orElse(null);
            if (company != null && company.getUser().getId().equals(user.getId())) {
                interview.setCompany(company);
            }
        } else {
            interview.setCompany(null);
        }

        Interview savedInterview = interviewRepository.save(interview);
        return InterviewDto.fromEntity(savedInterview);
    }

    public void deleteInterview(Long id) {
        User user = authService.getCurrentUser();
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        if (!interview.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        interviewRepository.delete(interview);
    }
}
