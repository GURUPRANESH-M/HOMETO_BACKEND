package com.example.HouseholdSystem.service;

import com.example.HouseholdSystem.dto.AssignTaskRequest;
import com.example.HouseholdSystem.entity.*;
import com.example.HouseholdSystem.repository.MembershipRepository;
import com.example.HouseholdSystem.repository.TaskAssignmentRepository;
import com.example.HouseholdSystem.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskAssignmentService {

    private final TaskAssignmentRepository assignmentRepository;
    private final TaskRepository taskRepository;
    private final MembershipRepository membershipRepository;

    public TaskAssignmentService(TaskAssignmentRepository assignmentRepository,
                                 TaskRepository taskRepository,
                                 MembershipRepository membershipRepository) {
        this.assignmentRepository = assignmentRepository;
        this.taskRepository = taskRepository;
        this.membershipRepository = membershipRepository;
    }

    public void assignTask(Long taskId, AssignTaskRequest request, User user) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Membership adminMembership = membershipRepository
                .findByUserIdAndGroupId(user.getId(), task.getGroup().getId())
                .orElseThrow(() -> new RuntimeException("Not in group"));

        if (adminMembership.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admin can assign tasks");
        }

        for (Long membershipId : request.getMembershipIds()) {

            Membership member = membershipRepository.findById(membershipId)
                    .orElseThrow(() -> new RuntimeException("Member not found"));

            TaskAssignment assignment = new TaskAssignment();
            assignment.setTask(task);
            assignment.setMembership(member);
            assignment.setTaskStatus(TaskStatus.PENDING);

            assignmentRepository.save(assignment);
        }
    }

    public void updateStatus(Long assignmentId, TaskStatus status, User loggedInUser) {
        TaskAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        Membership taskOwnerMembership = assignment.getMembership();

        Membership actorMembership = membershipRepository
                .findByUserIdAndGroupId(loggedInUser.getId(), taskOwnerMembership.getGroup().getId())
                .orElseThrow(() -> new RuntimeException("You are not in this group"));

        boolean isOwnTask = taskOwnerMembership.getUser().getId().equals(loggedInUser.getId());
        boolean isActorAdmin = actorMembership.getRole() == Role.ADMIN;

        if (!isOwnTask && !isActorAdmin) {
            throw new RuntimeException("Permission denied: You can only update your own tasks unless you are an Admin.");
        }

        assignment.setTaskStatus(status);
        assignmentRepository.save(assignment);
    }

    public List<TaskAssignment> getAssignments(Long taskId) {
        return assignmentRepository.findByTaskId(taskId);
    }

    @Transactional
    public void rotateTasks(Long groupId, User adminUser) {
        Membership adminMem = membershipRepository.findByUserIdAndGroupId(adminUser.getId(), groupId)
                .orElseThrow(() -> new RuntimeException("Not in group"));
        if (adminMem.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only Admins can rotate tasks");
        }

        List<Task> tasks = taskRepository.findByGroupId(groupId);
        List<Membership> members = membershipRepository.findByGroupId(groupId);

        if (tasks.isEmpty() || members.isEmpty()) {
            throw new RuntimeException("Need at least one task and one member to rotate");
        }

        int memberIndex = 0;
        for (Task task : tasks) {

            Membership assignedMember = members.get(memberIndex % members.size());

            TaskAssignment assignment = new TaskAssignment();
            assignment.setTask(task);
            assignment.setMembership(assignedMember);
            assignment.setTaskStatus(TaskStatus.PENDING);

            assignmentRepository.save(assignment);

            memberIndex++;
        }
    }

    @Transactional
    public void removeAssignment(Long assignmentId, User adminUser) {
        TaskAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        Long groupId = assignment.getTask().getGroup().getId();
        Membership actor = membershipRepository.findByUserIdAndGroupId(adminUser.getId(), groupId)
                .orElseThrow(() -> new RuntimeException("Not a member of this group"));

        if (actor.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can unassign tasks");
        }

        assignmentRepository.delete(assignment);
    }
}