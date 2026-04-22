package com.example.HouseholdSystem.dto;

import lombok.Data;

import java.util.List;

@Data
public class AssignTaskRequest {
    private List<Long> membershipIds;
}
