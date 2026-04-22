package com.example.HouseholdSystem.dto;

import lombok.Data;

@Data
public class CreateReportRequest {
    private Long accusedMembershipId;
    private String description;
}
