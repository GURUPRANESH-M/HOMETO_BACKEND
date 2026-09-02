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

    public TaskAssignmentService(
            TaskAssignmentRepository assignmentRepository,
            TaskRepository taskRepository,
            MembershipRepository membershipRepository) {

        this.assignmentRepository = assignmentRepository;
        this.taskRepository = taskRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public void assignTask(
            Long taskId,
            AssignTaskRequest request,
            User user) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        Long groupId = task.getGroup().getId();

        Membership adminMembership =
                membershipRepository
                        .findByUserIdAndGroupId(
                                user.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"));

        if (adminMembership.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only admins can assign tasks");
        }

        for (Long membershipId : request.getMembershipIds()) {

            Membership member =
                    membershipRepository.findById(membershipId)
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Member not found: " + membershipId));

            if (!member.getGroup().getId().equals(groupId)) {
                throw new RuntimeException(
                        "Cannot assign task to a member from another group");
            }

            boolean alreadyAssigned =
                    assignmentRepository.existsByTaskIdAndMembershipId(
                            taskId,
                            membershipId
                    );

            if (alreadyAssigned) {
                continue;
            }

            TaskAssignment assignment = new TaskAssignment();

            assignment.setTask(task);
            assignment.setMembership(member);
            assignment.setTaskStatus(TaskStatus.PENDING);

            assignmentRepository.save(assignment);
        }
    }

    public List<TaskAssignment> getAssignments(
            Long taskId,
            User currentUser) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        Long groupId = task.getGroup().getId();

        membershipRepository
                .findByUserIdAndGroupId(
                        currentUser.getId(),
                        groupId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "You are not a member of this group"
                        ));

        return assignmentRepository.findByTaskId(taskId);
    }

    public void updateStatus(
            Long assignmentId,
            TaskStatus status,
            User loggedInUser) {

        TaskAssignment assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Assignment not found"));

        Task task = assignment.getTask();

        Long groupId = task.getGroup().getId();

        Membership actorMembership =
                membershipRepository
                        .findByUserIdAndGroupId(
                                loggedInUser.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"));

        Membership taskOwnerMembership =
                assignment.getMembership();

        if (!taskOwnerMembership
                .getGroup()
                .getId()
                .equals(groupId)) {

            throw new RuntimeException(
                    "Invalid cross-group assignment");
        }

        boolean isOwnTask =
                taskOwnerMembership
                        .getUser()
                        .getId()
                        .equals(loggedInUser.getId());

        boolean isAdmin =
                actorMembership.getRole() == Role.ADMIN;

        if (!isOwnTask && !isAdmin) {
            throw new RuntimeException(
                    "Permission denied: You can only update "
                            + "your own tasks unless you are an Admin.");
        }

        assignment.setTaskStatus(status);

        assignmentRepository.save(assignment);
    }

    @Transactional
    public void rotateTasks(
            Long groupId,
            User adminUser) {

        Membership adminMembership =
                membershipRepository
                        .findByUserIdAndGroupId(
                                adminUser.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"));

        if (adminMembership.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only admins can rotate tasks");
        }

        List<Task> tasks =
                taskRepository.findByGroupId(groupId);

        List<Membership> members =
                membershipRepository.findByGroupId(groupId);

        if (tasks.isEmpty() || members.isEmpty()) {
            throw new RuntimeException(
                    "Need at least one task and one member to rotate");
        }

        int memberIndex = 0;

        for (Task task : tasks) {

            Membership assignedMember =
                    members.get(
                            memberIndex % members.size());

            boolean alreadyAssigned =
                    assignmentRepository.existsByTaskIdAndMembershipId(
                            task.getId(),
                            assignedMember.getId()
                    );

            if (!alreadyAssigned) {

                TaskAssignment assignment =
                        new TaskAssignment();

                assignment.setTask(task);
                assignment.setMembership(assignedMember);
                assignment.setTaskStatus(TaskStatus.PENDING);

                assignmentRepository.save(assignment);
            }

            memberIndex++;
        }
    }

    @Transactional
    public void removeAssignment(
            Long assignmentId,
            User adminUser) {

        TaskAssignment assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Assignment not found"));

        Task task = assignment.getTask();

        Long groupId = task.getGroup().getId();

        Membership actor =
                membershipRepository
                        .findByUserIdAndGroupId(
                                adminUser.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"));

        if (actor.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only admins can unassign tasks");
        }

        if (!assignment.getMembership()
                .getGroup()
                .getId()
                .equals(groupId)) {

            throw new RuntimeException(
                    "Invalid cross-group assignment");
        }

        assignmentRepository.delete(assignment);
    }
}