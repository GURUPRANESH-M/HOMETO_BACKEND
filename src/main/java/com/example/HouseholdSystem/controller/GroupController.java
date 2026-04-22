package com.example.HouseholdSystem.controller;

import com.example.HouseholdSystem.dto.CreateGroupRequest;
import com.example.HouseholdSystem.entity.Group;
import com.example.HouseholdSystem.entity.User;
import com.example.HouseholdSystem.repository.UserRepository;
import com.example.HouseholdSystem.service.GroupService;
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

    public GroupController(GroupService groupService,UserRepository userRepository) {
        this.groupService = groupService;
        this.userRepository = userRepository;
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
    public ResponseEntity<String> rename(@PathVariable Long groupId, @RequestBody Map<String, String> body) {
        groupService.updateGroupName(groupId, body.get("name"), getCurrentUser());
        return ResponseEntity.ok("Group renamed");
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<String> delete(@PathVariable Long groupId) {
        groupService.deleteGroup(groupId, getCurrentUser());
        return ResponseEntity.ok("Group deleted");
    }

}
