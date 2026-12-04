package com.jobtracker.repositories;

import com.jobtracker.entities.Company;
import com.jobtracker.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findByUser(User user);
    List<Company> findByUserAndNameContainingIgnoreCase(User user, String name);
    List<Company> findByUserAndIndustryContainingIgnoreCase(User user, String industry);
    List<Company> findByUserAndLocationContainingIgnoreCase(User user, String location);
}
