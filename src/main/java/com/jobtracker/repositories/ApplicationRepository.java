package com.jobtracker.repositories;

import com.jobtracker.entities.Application;
import com.jobtracker.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUser(User user);
    List<Application> findByUserAndStatus(User user, Application.ApplicationStatus status);
    List<Application> findByUserAndCompanyNameContainingIgnoreCase(User user, String companyName);
    List<Application> findByUserAndJobTitleContainingIgnoreCase(User user, String jobTitle);
    List<Application> findByUserAndLocationContainingIgnoreCase(User user, String location);

    @Query("SELECT a FROM Application a WHERE a.user = :user AND " +
           "(LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.location) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Application> searchApplications(User user, String search);

    @Query("SELECT a FROM Application a WHERE a.user = :user AND a.deadline < :date AND a.status NOT IN ('REJECTED', 'OFFER_RECEIVED')")
    List<Application> findOverdueDeadlines(User user, LocalDate date);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.user = :user")
    long countByUser(User user);

    @Query("SELECT a.status, COUNT(a) FROM Application a WHERE a.user = :user GROUP BY a.status")
    List<Object[]> countByStatusGroupBy(User user);
}
