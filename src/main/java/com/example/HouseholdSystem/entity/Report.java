package com.example.HouseholdSystem.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Membership reporter;
    @ManyToOne
    private Membership accused;
    private String description;

    @ManyToOne
    @JoinColumn(name = "group_id",nullable = false)
    private Group group;

    private LocalDateTime createdAt;
}
