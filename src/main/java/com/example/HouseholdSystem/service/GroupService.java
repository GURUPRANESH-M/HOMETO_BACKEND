package com.example.HouseholdSystem.service;

import com.example.HouseholdSystem.dto.CreateGroupRequest;
import com.example.HouseholdSystem.entity.Group;
import com.example.HouseholdSystem.entity.Membership;
import com.example.HouseholdSystem.entity.Role;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final MembershipRepository membershipRepository;
    private final TaskAssignmentRepository assignmentRepository;
    private final ReportRepository reportRepository;
    private final TaskRepository taskRepository;

    public GroupService(GroupRepository groupRepository, MembershipRepository membershipRepository, TaskAssignmentRepository assignmentRepository, ReportRepository reportRepository, TaskRepository taskRepository) {
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.assignmentRepository = assignmentRepository;
        this.reportRepository = reportRepository;
        this.taskRepository = taskRepository;
    }

    public Group createGroup(CreateGroupRequest request, User user) {

        Group group = new Group();
        group.setName(request.getName());
        group.setCreatedBy(user);

        String inviteCode = "HMT-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        group.setInviteCode(inviteCode);

        Group savedGroup = groupRepository.save(group);

        Membership membership = new Membership();
        membership.setUser(user);
        membership.setGroup(savedGroup);
        membership.setRole(Role.ADMIN);
        membership.setJoinedAt(LocalDateTime.now());

        membershipRepository.save(membership);

        return savedGroup;
    }
    public List<Group> getGroups(User user) {

        List<Membership> memberships = membershipRepository.findByUser(user);

        return memberships.stream()
                .map(Membership::getGroup)
                .toList();
    }

    @Transactional
    public void updateGroupName(Long groupId, String newName, User adminUser) {
        Membership adminMem = membershipRepository.findByUserIdAndGroupId(adminUser.getId(), groupId)
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        if (adminMem.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only Admins can rename the group");
        }

        Group group = groupRepository.findById(groupId).orElseThrow();
        group.setName(newName);
        groupRepository.save(group);
    }

    @Transactional
    public void deleteGroup(Long groupId, User adminUser) {

        assignmentRepository.deleteByTask_Group_Id(groupId);
        reportRepository.deleteByGroup_Id(groupId);
        taskRepository.deleteByGroup_Id(groupId);
        membershipRepository.deleteByGroup_Id(groupId);

        groupRepository.deleteById(groupId);
    }

}