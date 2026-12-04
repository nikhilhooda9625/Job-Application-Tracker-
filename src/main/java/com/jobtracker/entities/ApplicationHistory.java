package com.jobtracker.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "application_history")
public class ApplicationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Enumerated(EnumType.STRING)
    private Application.ApplicationStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Application.ApplicationStatus newStatus;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    public ApplicationHistory() {}

    public ApplicationHistory(Long id, Application application, Application.ApplicationStatus previousStatus, Application.ApplicationStatus newStatus, String note, LocalDateTime changedAt) {
        this.id = id;
        this.application = application;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.changedAt = changedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }

    public Application.ApplicationStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(Application.ApplicationStatus previousStatus) { this.previousStatus = previousStatus; }

    public Application.ApplicationStatus getNewStatus() { return newStatus; }
    public void setNewStatus(Application.ApplicationStatus newStatus) { this.newStatus = newStatus; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }
}
