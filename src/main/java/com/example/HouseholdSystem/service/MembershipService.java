package com.example.HouseholdSystem.service;

import com.example.HouseholdSystem.entity.Group;
import com.example.HouseholdSystem.entity.Membership;
import com.example.HouseholdSystem.entity.Role;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.GroupRepository;
import com.example.HouseholdSystem.repository.MembershipRepository;
import com.example.HouseholdSystem.repository.TaskAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final GroupRepository groupRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;

    public MembershipService(
            MembershipRepository membershipRepository,
            GroupRepository groupRepository,
            TaskAssignmentRepository taskAssignmentRepository) {

        this.membershipRepository = membershipRepository;
        this.groupRepository = groupRepository;
        this.taskAssignmentRepository = taskAssignmentRepository;
    }

    public void joinGroup(
            String inviteCode,
            User user) {

        if (inviteCode == null ||
                inviteCode.trim().isEmpty()) {

            throw new RuntimeException(
                    "Invite code is required"
            );
        }

        String cleanedCode =
                inviteCode.trim().toUpperCase();

        Group group =
                groupRepository
                        .findByInviteCode(cleanedCode)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid invite code"
                                )
                        );

        boolean alreadyMember =
                membershipRepository
                        .existsByUserAndGroup(
                                user,
                                group
                        );

        if (alreadyMember) {

            throw new RuntimeException(
                    "You are already a member of this group"
            );
        }

        Membership membership =
                new Membership();

        membership.setUser(user);
        membership.setGroup(group);
        membership.setRole(Role.MEMBER);
        membership.setJoinedAt(
                LocalDateTime.now()
        );

        membershipRepository.save(membership);
    }

    public String getInviteCode(
            Long groupId,
            User currentUser) {

        Group group =
                groupRepository
                        .findById(groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Group not found"
                                )
                        );

        Membership membership =
                membershipRepository
                        .findByUserIdAndGroupId(
                                currentUser.getId(),
                                groupId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"
                                )
                        );

        if (membership.getRole() != Role.ADMIN) {

            throw new RuntimeException(
                    "Only admins can view the invite code"
            );
        }

        if (group.getInviteCode() == null ||
                group.getInviteCode().trim().isEmpty()) {

            throw new RuntimeException(
                    "Invite code is not available"
            );
        }

        return group.getInviteCode();
    }

    @Transactional
    public void leaveGroup(
            Long groupId,
            User currentUser) {

        Membership myMembership =
                membershipRepository
                        .findByUserIdAndGroupId(
                                currentUser.getId(),
                                groupId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"
                                )
                        );

        if (myMembership.getRole() == Role.ADMIN) {

            List<Membership> groupMembers =
                    membershipRepository
                            .findByGroupId(groupId);

            long adminCount =
                    groupMembers.stream()
                            .filter(membership ->
                                    membership.getRole()
                                            == Role.ADMIN)
                            .count();

            if (adminCount <= 1) {

                throw new RuntimeException(
                        "You are the only admin. " +
                                "Promote another member to admin before leaving."
                );
            }
        }

        taskAssignmentRepository.deleteAll(
                taskAssignmentRepository
                        .findByMembershipId(
                                myMembership.getId()
                        )
        );

        membershipRepository.delete(myMembership);
    }

    @Transactional
    public void removeMember(
            Long groupId,
            Long membershipId,
            User adminUser) {

        Membership adminMem =
                membershipRepository
                        .findByUserIdAndGroupId(
                                adminUser.getId(),
                                groupId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"
                                )
                        );

        if (adminMem.getRole() != Role.ADMIN) {

            throw new RuntimeException(
                    "Only admins can remove members"
            );
        }

        Membership toRemove =
                membershipRepository
                        .findById(membershipId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Member record not found"
                                )
                        );

        if (!toRemove
                .getGroup()
                .getId()
                .equals(groupId)) {

            throw new RuntimeException(
                    "This member does not belong to this group"
            );
        }

        if (toRemove
                .getUser()
                .getId()
                .equals(adminUser.getId())) {

            throw new RuntimeException(
                    "You cannot remove yourself. " +
                            "Delete the group or promote another Admin first."
            );
        }

        taskAssignmentRepository.deleteAll(
                taskAssignmentRepository
                        .findByMembershipId(
                                membershipId
                        )
        );

        membershipRepository.delete(toRemove);
    }

    public List<Membership> getMembers(
            Long groupId,
            User currentUser) {

        membershipRepository
                .findByUserIdAndGroupId(
                        currentUser.getId(),
                        groupId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "You are not a member of this group"
                        )
                );

        return membershipRepository
                .findByGroupId(groupId);
    }
}