package com.jobtracker.services;

import com.jobtracker.dtos.ApplicationDto;
import com.jobtracker.entities.Application;
import com.jobtracker.entities.ApplicationHistory;
import com.jobtracker.entities.Company;
import com.jobtracker.entities.User;
import com.jobtracker.repositories.ApplicationHistoryRepository;
import com.jobtracker.repositories.ApplicationRepository;
import com.jobtracker.repositories.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationHistoryRepository applicationHistoryRepository;
    private final CompanyRepository companyRepository;
    private final AuthService authService;

    public ApplicationService(ApplicationRepository applicationRepository,
                             ApplicationHistoryRepository applicationHistoryRepository,
                             CompanyRepository companyRepository,
                             AuthService authService) {
        this.applicationRepository = applicationRepository;
        this.applicationHistoryRepository = applicationHistoryRepository;
        this.companyRepository = companyRepository;
        this.authService = authService;
    }

    public List<ApplicationDto> getAllApplications() {
        User user = authService.getCurrentUser();
        return applicationRepository.findByUser(user).stream()
                .map(ApplicationDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ApplicationDto> getApplicationsByStatus(String status) {
        User user = authService.getCurrentUser();
        Application.ApplicationStatus applicationStatus = Application.ApplicationStatus.valueOf(status.toUpperCase());
        return applicationRepository.findByUserAndStatus(user, applicationStatus).stream()
                .map(ApplicationDto::fromEntity)
                .collect(Collectors.toList());
    }

    public ApplicationDto getApplicationById(Long id) {
        User user = authService.getCurrentUser();
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        return ApplicationDto.fromEntity(application);
    }

    @Transactional
    public ApplicationDto createApplication(ApplicationDto applicationDto) {
        User user = authService.getCurrentUser();
        Application application = new Application();
        application.setUser(user);
        application.setCompanyName(applicationDto.getCompanyName());
        application.setJobTitle(applicationDto.getJobTitle());
        application.setDescription(applicationDto.getDescription());
        application.setJobType(Application.JobType.valueOf(applicationDto.getJobType().toUpperCase()));
        application.setLocation(applicationDto.getLocation());
        application.setApplicationDate(applicationDto.getApplicationDate());
        application.setDeadline(applicationDto.getDeadline());
        application.setUrl(applicationDto.getUrl());
        application.setSalary(applicationDto.getSalary());
        application.setStatus(Application.ApplicationStatus.valueOf(applicationDto.getStatus().toUpperCase()));
        application.setNotes(applicationDto.getNotes());

        if (applicationDto.getCompanyId() != null) {
            Company company = companyRepository.findById(applicationDto.getCompanyId())
                    .orElse(null);
            if (company != null && company.getUser().getId().equals(user.getId())) {
                application.setCompany(company);
            }
        }

        Application savedApplication = applicationRepository.save(application);

        // Create initial history entry
        ApplicationHistory history = new ApplicationHistory();
        history.setApplication(savedApplication);
        history.setNewStatus(savedApplication.getStatus());
        history.setChangedAt(java.time.LocalDateTime.now());
        applicationHistoryRepository.save(history);

        return ApplicationDto.fromEntity(savedApplication);
    }

    @Transactional
    public ApplicationDto updateApplication(Long id, ApplicationDto applicationDto) {
        User user = authService.getCurrentUser();
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        Application.ApplicationStatus oldStatus = application.getStatus();

        application.setCompanyName(applicationDto.getCompanyName());
        application.setJobTitle(applicationDto.getJobTitle());
        application.setDescription(applicationDto.getDescription());
        application.setJobType(Application.JobType.valueOf(applicationDto.getJobType().toUpperCase()));
        application.setLocation(applicationDto.getLocation());
        application.setApplicationDate(applicationDto.getApplicationDate());
        application.setDeadline(applicationDto.getDeadline());
        application.setUrl(applicationDto.getUrl());
        application.setSalary(applicationDto.getSalary());
        application.setStatus(Application.ApplicationStatus.valueOf(applicationDto.getStatus().toUpperCase()));
        application.setNotes(applicationDto.getNotes());

        if (applicationDto.getCompanyId() != null) {
            Company company = companyRepository.findById(applicationDto.getCompanyId())
                    .orElse(null);
            if (company != null && company.getUser().getId().equals(user.getId())) {
                application.setCompany(company);
            }
        } else {
            application.setCompany(null);
        }

        Application savedApplication = applicationRepository.save(application);

        // Create history entry if status changed
        if (!oldStatus.equals(savedApplication.getStatus())) {
            ApplicationHistory history = new ApplicationHistory();
            history.setApplication(savedApplication);
            history.setPreviousStatus(oldStatus);
            history.setNewStatus(savedApplication.getStatus());
            history.setChangedAt(java.time.LocalDateTime.now());
            applicationHistoryRepository.save(history);
        }

        return ApplicationDto.fromEntity(savedApplication);
    }

    public void deleteApplication(Long id) {
        User user = authService.getCurrentUser();
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        applicationRepository.delete(application);
    }

    public List<ApplicationDto> searchApplications(String query) {
        User user = authService.getCurrentUser();
        return applicationRepository.searchApplications(user, query).stream()
                .map(ApplicationDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ApplicationHistory> getApplicationHistory(Long applicationId) {
        User user = authService.getCurrentUser();
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        return applicationHistoryRepository.findByApplicationOrderByChangedAtDesc(application);
    }
}
