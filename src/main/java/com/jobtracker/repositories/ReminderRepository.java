package com.jobtracker.repositories;

import com.jobtracker.entities.Reminder;
import com.jobtracker.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByUser(User user);
    List<Reminder> findByUserAndCompleted(User user, Boolean completed);
    List<Reminder> findByUserAndType(User user, Reminder.ReminderType type);

    @Query("SELECT r FROM Reminder r WHERE r.user = :user AND r.completed = false AND r.remindAt < :now")
    List<Reminder> findOverdueReminders(User user, LocalDateTime now);

    @Query("SELECT r FROM Reminder r WHERE r.user = :user AND r.completed = false AND r.remindAt >= :now ORDER BY r.remindAt ASC")
    List<Reminder> findUpcomingReminders(User user, LocalDateTime now);
}
