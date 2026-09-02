package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.AssignTaskRequest;
import com.example.HouseholdSystem.entity.TaskStatus;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.UserRepository;
import com.example.HouseholdSystem.service.TaskAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
public class TaskAssignmentController {

    private final TaskAssignmentService assignmentService;
    private final UserRepository userRepository;

    public TaskAssignmentController(TaskAssignmentService assignmentService,
                                    UserRepository userRepository) {
        this.assignmentService = assignmentService;
        this.userRepository = userRepository;
    }

    @PostMapping("/tasks/{taskId}/assignments")
    public String assignTask(@PathVariable Long taskId,
                             @RequestBody AssignTaskRequest request) {

        User user = getCurrentUser();
        assignmentService.assignTask(taskId, request, user);

        return "Task assigned";
    }

    @GetMapping("/tasks/{taskId}/assignments")
    public ResponseEntity<?> getAssignments(
            @PathVariable Long taskId) {

        try {
            User user = getCurrentUser();

            return ResponseEntity.ok(
                    assignmentService.getAssignments(taskId, user)
            );

        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    @PatchMapping("/assignments/{assignmentId}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long assignmentId,
            @RequestParam TaskStatus status) {
        try {
            User user = getCurrentUser();
            assignmentService.updateStatus(assignmentId, status, user);
            return ResponseEntity.ok("Status updated");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @DeleteMapping("/assignments/{assignmentId}")
    public ResponseEntity<String> unassign(@PathVariable Long assignmentId) {
        try {
            assignmentService.removeAssignment(assignmentId, getCurrentUser());
            return ResponseEntity.ok("Member unassigned successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}