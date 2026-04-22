package com.example.HouseholdSystem.service;

import com.example.HouseholdSystem.dto.AddMemberRequest;
import com.example.HouseholdSystem.entity.Group;
import com.example.HouseholdSystem.entity.Membership;
import com.example.HouseholdSystem.entity.Role;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.GroupRepository;
import com.example.HouseholdSystem.repository.MembershipRepository;
import com.example.HouseholdSystem.repository.TaskAssignmentRepository;
import com.example.HouseholdSystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;

    public MembershipService(MembershipRepository membershipRepository, UserRepository userRepository, GroupRepository groupRepository, TaskAssignmentRepository taskAssignmentRepository) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.taskAssignmentRepository = taskAssignmentRepository;
    }

    public void addMember(Long groupId, AddMemberRequest request, User adminUser) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        Membership adminMem = membershipRepository.findByUserIdAndGroupId(adminUser.getId(), groupId)
                .orElseThrow(() -> new RuntimeException("You are not a member of this group"));

        if (adminMem.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can add members");
        }

        User newUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User to add not found"));

        if (membershipRepository.existsByUserAndGroup(newUser, group)) {
            throw new RuntimeException("User is already a member of this group");
        }

        Membership membership = new Membership();
        membership.setUser(newUser);
        membership.setGroup(group);
        membership.setRole(Role.MEMBER);
        membership.setJoinedAt(LocalDateTime.now());

        membershipRepository.save(membership);
    }

    @Transactional
    public void removeMember(Long groupId, Long membershipId, User adminUser) {
        Membership adminMem = membershipRepository.findByUserIdAndGroupId(adminUser.getId(), groupId)
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        if (adminMem.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can remove members");
        }

        Membership toRemove = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new RuntimeException("Member record not found"));

        if (toRemove.getUser().getId().equals(adminUser.getId())) {
            throw new RuntimeException("You cannot remove yourself. Delete the group or promote another Admin first.");
        }

        taskAssignmentRepository.deleteAll(taskAssignmentRepository.findByMembershipId(membershipId));

        membershipRepository.delete(toRemove);
    }

    public List<Membership> getMembers(Long groupId) {
        return membershipRepository.findByGroupId(groupId);
    }
}