package com.jobtracker.repositories;

import com.jobtracker.entities.Interview;
import com.jobtracker.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByUser(User user);
    List<Interview> findByUserAndStatus(User user, Interview.InterviewStatus status);
    List<Interview> findByUserAndInterviewDateAfterOrderByInterviewDateAsc(User user, LocalDate date);
    List<Interview> findByUserAndInterviewDateBeforeOrderByInterviewDateDesc(User user, LocalDate date);

    @Query("SELECT i FROM Interview i WHERE i.user = :user AND i.status = 'SCHEDULED' AND i.interviewDate >= :today ORDER BY i.interviewDate ASC, i.interviewTime ASC")
    List<Interview> findUpcomingInterviews(User user, LocalDate today);

    @Query("SELECT i FROM Interview i WHERE i.user = :user AND i.status = 'SCHEDULED' AND i.interviewDate < :today")
    List<Interview> findPastScheduledInterviews(User user, LocalDate today);
}
