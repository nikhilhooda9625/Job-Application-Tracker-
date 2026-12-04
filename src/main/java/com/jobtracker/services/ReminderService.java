package com.jobtracker.services;

import com.jobtracker.dtos.ReminderDto;
import com.jobtracker.entities.Application;
import com.jobtracker.entities.Interview;
import com.jobtracker.entities.Reminder;
import com.jobtracker.entities.User;
import com.jobtracker.repositories.ApplicationRepository;
import com.jobtracker.repositories.InterviewRepository;
import com.jobtracker.repositories.ReminderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final AuthService authService;

    public ReminderService(ReminderRepository reminderRepository,
                          ApplicationRepository applicationRepository,
                          InterviewRepository interviewRepository,
                          AuthService authService) {
        this.reminderRepository = reminderRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.authService = authService;
    }

    public List<ReminderDto> getAllReminders() {
        User user = authService.getCurrentUser();
        return reminderRepository.findByUser(user).stream()
                .map(ReminderDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ReminderDto> getActiveReminders() {
        User user = authService.getCurrentUser();
        return reminderRepository.findByUserAndCompleted(user, false).stream()
                .map(ReminderDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ReminderDto> getCompletedReminders() {
        User user = authService.getCurrentUser();
        return reminderRepository.findByUserAndCompleted(user, true).stream()
                .map(ReminderDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ReminderDto> getOverdueReminders() {
        User user = authService.getCurrentUser();
        return reminderRepository.findOverdueReminders(user, LocalDateTime.now()).stream()
                .map(ReminderDto::fromEntity)
                .collect(Collectors.toList());
    }

    public ReminderDto getReminderById(Long id) {
        User user = authService.getCurrentUser();
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));

        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        return ReminderDto.fromEntity(reminder);
    }

    public ReminderDto createReminder(ReminderDto reminderDto) {
        User user = authService.getCurrentUser();
        Reminder reminder = new Reminder();
        reminder.setUser(user);
        reminder.setTitle(reminderDto.getTitle());
        reminder.setMessage(reminderDto.getMessage());
        reminder.setRemindAt(reminderDto.getRemindAt());
        reminder.setType(Reminder.ReminderType.valueOf(reminderDto.getType().toUpperCase()));
        reminder.setCompleted(false);

        if (reminderDto.getApplicationId() != null) {
            Application application = applicationRepository.findById(reminderDto.getApplicationId())
                    .orElse(null);
            if (application != null && application.getUser().getId().equals(user.getId())) {
                reminder.setApplication(application);
            }
        }

        if (reminderDto.getInterviewId() != null) {
            Interview interview = interviewRepository.findById(reminderDto.getInterviewId())
                    .orElse(null);
            if (interview != null && interview.getUser().getId().equals(user.getId())) {
                reminder.setInterview(interview);
            }
        }

        Reminder savedReminder = reminderRepository.save(reminder);
        return ReminderDto.fromEntity(savedReminder);
    }

    public ReminderDto updateReminder(Long id, ReminderDto reminderDto) {
        User user = authService.getCurrentUser();
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));

        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        reminder.setTitle(reminderDto.getTitle());
        reminder.setMessage(reminderDto.getMessage());
        reminder.setRemindAt(reminderDto.getRemindAt());
        reminder.setType(Reminder.ReminderType.valueOf(reminderDto.getType().toUpperCase()));
        reminder.setCompleted(reminderDto.getCompleted());

        if (reminderDto.getApplicationId() != null) {
            Application application = applicationRepository.findById(reminderDto.getApplicationId())
                    .orElse(null);
            if (application != null && application.getUser().getId().equals(user.getId())) {
                reminder.setApplication(application);
            }
        } else {
            reminder.setApplication(null);
        }

        if (reminderDto.getInterviewId() != null) {
            Interview interview = interviewRepository.findById(reminderDto.getInterviewId())
                    .orElse(null);
            if (interview != null && interview.getUser().getId().equals(user.getId())) {
                reminder.setInterview(interview);
            }
        } else {
            reminder.setInterview(null);
        }

        Reminder savedReminder = reminderRepository.save(reminder);
        return ReminderDto.fromEntity(savedReminder);
    }

    public ReminderDto markAsComplete(Long id) {
        User user = authService.getCurrentUser();
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));

        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        reminder.setCompleted(true);
        Reminder savedReminder = reminderRepository.save(reminder);
        return ReminderDto.fromEntity(savedReminder);
    }

    public void deleteReminder(Long id) {
        User user = authService.getCurrentUser();
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));

        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        reminderRepository.delete(reminder);
    }
}
