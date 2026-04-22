package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.AddMemberRequest;
import com.example.HouseholdSystem.entity.Membership;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.UserRepository;
import com.example.HouseholdSystem.service.MembershipService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class MembershipController {

    private final MembershipService membershipService;
    private final UserRepository userRepository;

    public MembershipController(MembershipService membershipService,
                                UserRepository userRepository) {
        this.membershipService = membershipService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{groupId}/members")
    public ResponseEntity<String> addMember(@PathVariable Long groupId,
                                            @RequestBody AddMemberRequest request) {
        try {
            membershipService.addMember(groupId, request, getCurrentUser());
            return ResponseEntity.ok("Member added successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{groupId}/members")
    public List<Membership> getMembers(@PathVariable Long groupId) {
        return membershipService.getMembers(groupId);
    }

    @DeleteMapping("/{groupId}/members/{membershipId}")
    public ResponseEntity<String> removeMember(@PathVariable Long groupId, @PathVariable Long membershipId) {
        try {
            membershipService.removeMember(groupId, membershipId, getCurrentUser());
            return ResponseEntity.ok("Member removed successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private User getCurrentUser() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user;
    }
}