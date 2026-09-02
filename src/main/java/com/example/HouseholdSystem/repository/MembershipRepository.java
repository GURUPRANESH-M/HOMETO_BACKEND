package com.example.HouseholdSystem.repository;

import com.example.HouseholdSystem.entity.Group;
import com.example.HouseholdSystem.entity.Membership;
import com.example.HouseholdSystem.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership,Long> {

    Optional<Membership> findByUserIdAndGroupId(Long userId, Long groupId);
    List<Membership> findByGroupId(Long groupId);
    boolean existsByUserAndGroup(User user, Group group);
    List<Membership> findByUser(User user);
    @Modifying
    @Transactional
    void deleteByGroup_Id(Long groupId);





}
