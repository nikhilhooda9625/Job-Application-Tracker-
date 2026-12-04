package com.jobtracker.controllers;

import com.jobtracker.dtos.ApplicationDto;
import com.jobtracker.entities.ApplicationHistory;
import com.jobtracker.services.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public ResponseEntity<List<ApplicationDto>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ApplicationDto>> getApplicationsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(applicationService.getApplicationsByStatus(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDto> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @PostMapping
    public ResponseEntity<ApplicationDto> createApplication(@Valid @RequestBody ApplicationDto applicationDto) {
        return ResponseEntity.ok(applicationService.createApplication(applicationDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApplicationDto> updateApplication(@PathVariable Long id, @Valid @RequestBody ApplicationDto applicationDto) {
        return ResponseEntity.ok(applicationService.updateApplication(id, applicationDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(@PathVariable Long id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<ApplicationDto>> searchApplications(@RequestParam String query) {
        return ResponseEntity.ok(applicationService.searchApplications(query));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<ApplicationHistory>> getApplicationHistory(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationHistory(id));
    }
}
