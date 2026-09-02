package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.CreateGroupRequest;
import com.example.HouseholdSystem.entity.Group;
import com.example.HouseholdSystem.entity.Membership;
import com.example.HouseholdSystem.entity.Role;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.*;
import com.example.HouseholdSystem.service.GroupService;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/groups")
public class GroupController {

    private final GroupService groupService;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final GroupRepository groupRepository;
    private final ReportRepository reportRepository;
    private final TaskRepository taskRepository;
    private final TaskAssignmentRepository assignmentRepository;

    public GroupController(GroupService groupService, UserRepository userRepository,
                           MembershipRepository membershipRepository,
                           GroupRepository groupRepository,
                           ReportRepository reportRepository, TaskRepository taskRepository,
                           TaskAssignmentRepository assignmentRepository) {
        this.groupService = groupService;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.groupRepository = groupRepository;
        this.reportRepository = reportRepository;
        this.taskRepository = taskRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @PostMapping
    public Group createGroup(@RequestBody CreateGroupRequest request) {
        User user = getCurrentUser();
        return groupService.createGroup(request, user);
    }

    @GetMapping
    public List<Group> getGroups() {
        User user = getCurrentUser();
        return groupService.getGroups(user);
    }
    private User getCurrentUser() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<String> rename(
            @PathVariable Long groupId,
            @RequestBody Map<String, String> body) {

        groupService.updateGroupName(
                groupId,
                body.get("name"),
                getCurrentUser()
        );

        return ResponseEntity.ok("Group renamed");
    }

    @Transactional
    public void deleteGroup(Long groupId, User adminUser) {

        Membership adminMem = membershipRepository
                .findByUserIdAndGroupId(adminUser.getId(), groupId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "You are not a member of this group"
                        )
                );

        if (adminMem.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only admins can delete the group"
            );
        }

        groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new RuntimeException("Group not found")
                );

        assignmentRepository.deleteByTask_Group_Id(groupId);
        reportRepository.deleteByGroup_Id(groupId);
        taskRepository.deleteByGroup_Id(groupId);
        membershipRepository.deleteByGroup_Id(groupId);

        groupRepository.deleteById(groupId);
    }

}
