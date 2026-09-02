package com.example.HouseholdSystem.service;

import com.example.HouseholdSystem.dto.CreateTaskRequest;
import com.example.HouseholdSystem.entity.*;
import com.example.HouseholdSystem.repository.GroupRepository;
import com.example.HouseholdSystem.repository.MembershipRepository;
import com.example.HouseholdSystem.repository.TaskAssignmentRepository;
import com.example.HouseholdSystem.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final GroupRepository groupRepository;
    private final MembershipRepository membershipRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;

    public TaskService(
            TaskRepository taskRepository,
            GroupRepository groupRepository,
            MembershipRepository membershipRepository,
            TaskAssignmentRepository taskAssignmentRepository) {

        this.taskRepository = taskRepository;
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.taskAssignmentRepository = taskAssignmentRepository;
    }

    public List<Task> getTasks(Long groupId, User user) {

        System.out.println("========== GET TASKS ==========");
        System.out.println("Logged-in User ID: " + user.getId());
        System.out.println("Logged-in User Email: " + user.getEmail());
        System.out.println("Requested Group ID: " + groupId);

        membershipRepository.findByUserIdAndGroupId(user.getId(), groupId)
                .orElseThrow(() -> {
                    System.out.println("❌ MEMBERSHIP NOT FOUND");
                    return new RuntimeException(
                            "You are not a member of this group"
                    );
                });

        System.out.println("✅ MEMBERSHIP FOUND");

        return taskRepository.findByGroupId(groupId);
    }

    public void createTask(
            Long groupId,
            CreateTaskRequest request,
            User user) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new RuntimeException("Group not found"));

        Membership membership = membershipRepository
                .findByUserIdAndGroupId(user.getId(), groupId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "You are not a member of this group"));

        if (membership.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only admins can create tasks for this group");
        }

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setGroup(group);
        task.setCreatedBy(membership);
        task.setCreatedAt(LocalDateTime.now());

        taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(
            Long groupId,
            Long taskId,
            User adminUser) {

        Membership adminMem =
                membershipRepository
                        .findByUserIdAndGroupId(
                                adminUser.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException("Unauthorized"));

        if (adminMem.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only admins can delete tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        if (!task.getGroup().getId().equals(groupId)) {
            throw new RuntimeException(
                    "Task does not belong to this group");
        }

        List<TaskAssignment> assignments =
                taskAssignmentRepository.findByTaskId(taskId);

        taskAssignmentRepository.deleteAll(assignments);

        taskRepository.delete(task);
    }
}