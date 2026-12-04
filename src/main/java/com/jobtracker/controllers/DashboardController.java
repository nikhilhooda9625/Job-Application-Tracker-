package com.jobtracker.controllers;

import com.jobtracker.entities.Application;
import com.jobtracker.entities.User;
import com.jobtracker.repositories.ApplicationRepository;
import com.jobtracker.repositories.InterviewRepository;
import com.jobtracker.services.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final AuthService authService;

    public DashboardController(ApplicationRepository applicationRepository,
                              InterviewRepository interviewRepository,
                              AuthService authService) {
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.authService = authService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        User user = authService.getCurrentUser();
        List<Application> applications = applicationRepository.findByUser(user);

        Map<String, Object> stats = new HashMap<>();

        long totalApplications = applications.size();
        long applied = applications.stream().filter(a -> a.getStatus() == Application.ApplicationStatus.APPLIED).count();
        long inProgress = applications.stream()
                .filter(a -> a.getStatus() == Application.ApplicationStatus.UNDER_REVIEW ||
                            a.getStatus() == Application.ApplicationStatus.ASSESSMENT ||
                            a.getStatus() == Application.ApplicationStatus.INTERVIEW_SCHEDULED).count();
        long interviewsScheduled = applications.stream()
                .filter(a -> a.getStatus() == Application.ApplicationStatus.INTERVIEW_SCHEDULED).count();
        long offersReceived = applications.stream()
                .filter(a -> a.getStatus() == Application.ApplicationStatus.OFFER_RECEIVED).count();
        long rejected = applications.stream()
                .filter(a -> a.getStatus() == Application.ApplicationStatus.REJECTED).count();

        stats.put("totalApplications", totalApplications);
        stats.put("applied", applied);
        stats.put("inProgress", inProgress);
        stats.put("interviewsScheduled", interviewsScheduled);
        stats.put("offersReceived", offersReceived);
        stats.put("rejected", rejected);

        // Conversion rates
        double interviewConversionRate = totalApplications > 0 ? (interviewsScheduled * 100.0 / totalApplications) : 0;
        double offerConversionRate = interviewsScheduled > 0 ? (offersReceived * 100.0 / interviewsScheduled) : 0;
        double overallConversionRate = totalApplications > 0 ? (offersReceived * 100.0 / totalApplications) : 0;

        stats.put("interviewConversionRate", Math.round(interviewConversionRate * 100.0) / 100.0);
        stats.put("offerConversionRate", Math.round(offerConversionRate * 100.0) / 100.0);
        stats.put("overallConversionRate", Math.round(overallConversionRate * 100.0) / 100.0);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/applications-by-month")
    public ResponseEntity<Map<String, Long>> getApplicationsByMonth() {
        User user = authService.getCurrentUser();
        List<Application> applications = applicationRepository.findByUser(user);

        Map<String, Long> monthlyData = new HashMap<>();
        for (int i = 1; i <= 12; i++) {
            final int month = i;
            long count = applications.stream()
                    .filter(a -> a.getApplicationDate() != null)
                    .filter(a -> a.getApplicationDate().getMonthValue() == month)
                    .count();
            monthlyData.put(String.valueOf(month), count);
        }

        return ResponseEntity.ok(monthlyData);
    }

    @GetMapping("/status-breakdown")
    public ResponseEntity<Map<String, Long>> getStatusBreakdown() {
        User user = authService.getCurrentUser();
        List<Object[]> statusCounts = applicationRepository.countByStatusGroupBy(user);

        Map<String, Long> statusBreakdown = new HashMap<>();
        for (Object[] row : statusCounts) {
            Application.ApplicationStatus status = (Application.ApplicationStatus) row[0];
            Long count = (Long) row[1];
            statusBreakdown.put(status.name(), count);
        }

        return ResponseEntity.ok(statusBreakdown);
    }

    @GetMapping("/upcoming-interviews")
    public ResponseEntity<List<?>> getUpcomingInterviews() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(interviewRepository.findUpcomingInterviews(user, LocalDate.now()));
    }

    @GetMapping("/top-companies")
    public ResponseEntity<Map<String, Long>> getTopCompanies() {
        User user = authService.getCurrentUser();
        List<Application> applications = applicationRepository.findByUser(user);

        Map<String, Long> companyCounts = new HashMap<>();
        applications.forEach(app -> {
            String companyName = app.getCompanyName();
            companyCounts.put(companyName, companyCounts.getOrDefault(companyName, 0L) + 1);
        });

        // Sort and get top 10
        return ResponseEntity.ok(companyCounts.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(10)
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        java.util.LinkedHashMap::new
                )));
    }
}
