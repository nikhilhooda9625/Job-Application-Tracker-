package com.jobtracker.repositories;

import com.jobtracker.entities.Application;
import com.jobtracker.entities.ApplicationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationHistoryRepository extends JpaRepository<ApplicationHistory, Long> {
    List<ApplicationHistory> findByApplicationOrderByChangedAtDesc(Application application);
}
