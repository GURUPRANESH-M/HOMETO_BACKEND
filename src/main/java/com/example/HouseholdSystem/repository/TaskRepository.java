package com.example.HouseholdSystem.repository;

import com.example.HouseholdSystem.entity.Task;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByGroupId(Long groupId);
    @Modifying
    @Transactional
    void deleteByGroup_Id(Long groupId);

}
