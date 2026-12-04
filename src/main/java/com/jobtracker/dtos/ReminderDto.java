package com.jobtracker.dtos;

import com.jobtracker.entities.Reminder;

import java.time.LocalDateTime;

public class ReminderDto {
    private Long id;
    private Long applicationId;
    private Long interviewId;
    private String title;
    private String message;
    private LocalDateTime remindAt;
    private String type;
    private Boolean completed;
    private LocalDateTime createdAt;

    public ReminderDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public Long getInterviewId() { return interviewId; }
    public void setInterviewId(Long interviewId) { this.interviewId = interviewId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getRemindAt() { return remindAt; }
    public void setRemindAt(LocalDateTime remindAt) { this.remindAt = remindAt; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static ReminderDto fromEntity(Reminder reminder) {
        ReminderDto dto = new ReminderDto();
        dto.setId(reminder.getId());
        dto.setApplicationId(reminder.getApplication() != null ? reminder.getApplication().getId() : null);
        dto.setInterviewId(reminder.getInterview() != null ? reminder.getInterview().getId() : null);
        dto.setTitle(reminder.getTitle());
        dto.setMessage(reminder.getMessage());
        dto.setRemindAt(reminder.getRemindAt());
        dto.setType(reminder.getType().name());
        dto.setCompleted(reminder.getCompleted());
        dto.setCreatedAt(reminder.getCreatedAt());
        return dto;
    }
}
