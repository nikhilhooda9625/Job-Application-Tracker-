package com.jobtracker.controllers;

import com.jobtracker.dtos.ReminderDto;
import com.jobtracker.services.ReminderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping
    public ResponseEntity<List<ReminderDto>> getAllReminders() {
        return ResponseEntity.ok(reminderService.getAllReminders());
    }

    @GetMapping("/active")
    public ResponseEntity<List<ReminderDto>> getActiveReminders() {
        return ResponseEntity.ok(reminderService.getActiveReminders());
    }

    @GetMapping("/completed")
    public ResponseEntity<List<ReminderDto>> getCompletedReminders() {
        return ResponseEntity.ok(reminderService.getCompletedReminders());
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<ReminderDto>> getOverdueReminders() {
        return ResponseEntity.ok(reminderService.getOverdueReminders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReminderDto> getReminderById(@PathVariable Long id) {
        return ResponseEntity.ok(reminderService.getReminderById(id));
    }

    @PostMapping
    public ResponseEntity<ReminderDto> createReminder(@Valid @RequestBody ReminderDto reminderDto) {
        return ResponseEntity.ok(reminderService.createReminder(reminderDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReminderDto> updateReminder(@PathVariable Long id, @Valid @RequestBody ReminderDto reminderDto) {
        return ResponseEntity.ok(reminderService.updateReminder(id, reminderDto));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ReminderDto> markAsComplete(@PathVariable Long id) {
        return ResponseEntity.ok(reminderService.markAsComplete(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id) {
        reminderService.deleteReminder(id);
        return ResponseEntity.noContent().build();
    }
}
