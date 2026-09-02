package com.example.HouseholdSystem.repository;

import com.example.HouseholdSystem.entity.TaskAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface TaskAssignmentRepository
        extends JpaRepository<TaskAssignment, Long> {

    List<TaskAssignment> findByTaskId(Long taskId);

    List<TaskAssignment> findByMembershipId(Long membershipId);

    boolean existsByTaskIdAndMembershipId(
            Long taskId,
            Long membershipId
    );

    @Modifying
    @Transactional
    void deleteByTask_Group_Id(Long groupId);
}