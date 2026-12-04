package com.jobtracker.repositories;

import com.jobtracker.entities.Notification;
import com.jobtracker.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    List<Notification> findByUserAndReadOrderByCreatedAtDesc(User user, Boolean read);
    long countByUserAndRead(User user, Boolean read);
}
