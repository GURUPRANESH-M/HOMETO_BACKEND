package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.CreateTaskRequest;
import com.example.HouseholdSystem.entity.Task;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.UserRepository;
import com.example.HouseholdSystem.service.TaskAssignmentService;
import com.example.HouseholdSystem.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;
    private final TaskAssignmentService assignmentService;

    public TaskController(
            TaskService taskService,
            UserRepository userRepository,
            TaskAssignmentService assignmentService) {

        this.taskService = taskService;
        this.userRepository = userRepository;
        this.assignmentService = assignmentService;
    }

    @PostMapping("/{groupId}/tasks")
    public ResponseEntity<String> createTask(
            @PathVariable Long groupId,
            @RequestBody CreateTaskRequest request) {

        try {
            User user = getCurrentUser();

            taskService.createTask(
                    groupId,
                    request,
                    user
            );

            return ResponseEntity.ok(
                    "Task created successfully"
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/tasks")
    public ResponseEntity<?> getTasks(
            @PathVariable Long groupId) {

        try {
            User user = getCurrentUser();

            List<Task> tasks =
                    taskService.getTasks(
                            groupId,
                            user
                    );

            return ResponseEntity.ok(tasks);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @PostMapping("/{groupId}/assignments/rotate")
    public ResponseEntity<String> rotate(
            @PathVariable Long groupId) {

        try {
            assignmentService.rotateTasks(
                    groupId,
                    getCurrentUser()
            );

            return ResponseEntity.ok(
                    "Tasks rotated successfully!"
            );

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/{groupId}/tasks/{taskId}")
    public ResponseEntity<String> deleteTask(
            @PathVariable Long groupId,
            @PathVariable Long taskId) {

        try {
            taskService.deleteTask(
                    groupId,
                    taskId,
                    getCurrentUser()
            );

            return ResponseEntity.ok(
                    "Task deleted successfully"
            );

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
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
                        new RuntimeException(
                                "User not found"
                        ));
    }
}