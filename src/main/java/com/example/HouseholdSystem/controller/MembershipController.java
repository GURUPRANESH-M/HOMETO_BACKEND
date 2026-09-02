package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.JoinGroupRequest;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.UserRepository;
import com.example.HouseholdSystem.service.MembershipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/groups")
public class MembershipController {

    private final MembershipService membershipService;
    private final UserRepository userRepository;

    public MembershipController(
            MembershipService membershipService,
            UserRepository userRepository) {

        this.membershipService = membershipService;
        this.userRepository = userRepository;
    }

    @PostMapping("/join")
    public ResponseEntity<String> joinGroup(
            @RequestBody JoinGroupRequest request) {

        System.out.println("====== JOIN GROUP ENDPOINT HIT ======");
        System.out.println("Invite Code: " + request.getInviteCode());

        try {

            membershipService.joinGroup(
                    request.getInviteCode(),
                    getCurrentUser()
            );

            return ResponseEntity.ok(
                    "Joined group successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/invite-code")
    public ResponseEntity<?> getInviteCode(
            @PathVariable Long groupId) {

        try {

            User currentUser = getCurrentUser();

            String inviteCode =
                    membershipService.getInviteCode(
                            groupId,
                            currentUser
                    );

            return ResponseEntity.ok(inviteCode);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/{groupId}/leave")
    public ResponseEntity<String> leaveGroup(
            @PathVariable Long groupId) {

        try {

            membershipService.leaveGroup(
                    groupId,
                    getCurrentUser()
            );

            return ResponseEntity.ok(
                    "You have left the group successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<?> getMembers(
            @PathVariable Long groupId) {

        try {

            User currentUser = getCurrentUser();

            return ResponseEntity.ok(
                    membershipService.getMembers(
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
                        )
                );
    }
}