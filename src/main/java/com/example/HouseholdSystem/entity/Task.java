package com.example.HouseholdSystem.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Data
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    @ManyToOne
    @JoinColumn(name = "group_id",nullable = false)
    private Group group;

    @ManyToOne
    @JoinColumn(name = "created_by",nullable = false)
    private Membership createdBy;

    private LocalDateTime createdAt;

}
