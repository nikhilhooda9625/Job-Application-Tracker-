package com.jobtracker.dtos;

import com.jobtracker.entities.Application;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ApplicationDto {
    private Long id;
    private Long companyId;
    private String companyName;
    private String jobTitle;
    private String description;
    private String jobType;
    private String location;
    private LocalDate applicationDate;
    private LocalDate deadline;
    private String url;
    private String salary;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ApplicationDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static ApplicationDto fromEntity(Application application) {
        ApplicationDto dto = new ApplicationDto();
        dto.setId(application.getId());
        dto.setCompanyId(application.getCompany() != null ? application.getCompany().getId() : null);
        dto.setCompanyName(application.getCompanyName());
        dto.setJobTitle(application.getJobTitle());
        dto.setDescription(application.getDescription());
        dto.setJobType(application.getJobType().name());
        dto.setLocation(application.getLocation());
        dto.setApplicationDate(application.getApplicationDate());
        dto.setDeadline(application.getDeadline());
        dto.setUrl(application.getUrl());
        dto.setSalary(application.getSalary());
        dto.setStatus(application.getStatus().name());
        dto.setNotes(application.getNotes());
        dto.setCreatedAt(application.getCreatedAt());
        dto.setUpdatedAt(application.getUpdatedAt());
        return dto;
    }
}
