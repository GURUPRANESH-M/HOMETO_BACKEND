package com.example.HouseholdSystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
        name = "household_groups",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "invite_code")
        }
)
@Data
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "invite_code", nullable = false, unique = true)
    private String inviteCode;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
}