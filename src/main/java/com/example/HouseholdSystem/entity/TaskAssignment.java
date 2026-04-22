package com.example.HouseholdSystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "task_assignments")
@Data
public class TaskAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id",nullable = false)
    private Task task;

    @ManyToOne
    @JoinColumn(name = "membership_id",nullable = false)
    private Membership membership;

    @Enumerated(EnumType.STRING)
    private TaskStatus taskStatus;
}
