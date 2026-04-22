package com.example.HouseholdSystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "household_groups")
@Data
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "created_by" , nullable = false)
    private User createdBy;
}
