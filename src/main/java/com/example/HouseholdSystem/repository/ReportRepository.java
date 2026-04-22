package com.example.HouseholdSystem.repository;

import com.example.HouseholdSystem.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByGroupId(Long groupId);
    @Modifying
    @Transactional
    void deleteByGroup_Id(Long groupId);

}
