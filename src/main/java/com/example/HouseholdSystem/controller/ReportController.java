package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.CreateReportRequest;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.UserRepository;
import com.example.HouseholdSystem.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/groups")
public class ReportController {

    private final ReportService reportService;
    private final UserRepository userRepository;

    public ReportController(
            ReportService reportService,
            UserRepository userRepository) {

        this.reportService = reportService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{groupId}/reports")
    public ResponseEntity<String> report(
            @PathVariable Long groupId,
            @RequestBody CreateReportRequest request) {

        try {

            reportService.createReport(
                    groupId,
                    request,
                    getCurrentUser()
            );

            return ResponseEntity.ok("Reported successfully");

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/reports")
    public ResponseEntity<?> getGroupReports(
            @PathVariable Long groupId) {

        try {

            User currentUser = getCurrentUser();

            return ResponseEntity.ok(
                    reportService.getReportsByGroup(
                            groupId,
                            currentUser
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/reports/{reportId}")
    public ResponseEntity<String> deleteReport(
            @PathVariable Long reportId) {

        try {

            reportService.deleteReport(
                    reportId,
                    getCurrentUser()
            );

            return ResponseEntity.ok(
                    "Report dismissed successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    private User getCurrentUser() {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}