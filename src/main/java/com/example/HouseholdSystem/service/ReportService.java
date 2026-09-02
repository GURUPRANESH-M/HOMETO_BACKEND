package com.example.HouseholdSystem.service;

import com.example.HouseholdSystem.dto.CreateReportRequest;
import com.example.HouseholdSystem.entity.*;
import com.example.HouseholdSystem.repository.GroupRepository;
import com.example.HouseholdSystem.repository.MembershipRepository;
import com.example.HouseholdSystem.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final MembershipRepository membershipRepository;
    private final GroupRepository groupRepository;

    public ReportService(
            ReportRepository reportRepository,
            MembershipRepository membershipRepository,
            GroupRepository groupRepository) {

        this.reportRepository = reportRepository;
        this.membershipRepository = membershipRepository;
        this.groupRepository = groupRepository;
    }

    public void createReport(
            Long groupId,
            CreateReportRequest request,
            User user) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new RuntimeException("Group not found"));

        Membership reporter =
                membershipRepository
                        .findByUserIdAndGroupId(
                                user.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"));

        Membership accused =
                membershipRepository
                        .findById(request.getAccusedMembershipId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid member"));

        if (!accused.getGroup().getId().equals(groupId)) {

            throw new RuntimeException(
                    "The accused member does not belong to this group");
        }

        if (accused.getUser().getId().equals(user.getId())) {

            throw new RuntimeException(
                    "You cannot report yourself");
        }

        Report report = new Report();

        report.setReporter(reporter);
        report.setAccused(accused);
        report.setDescription(request.getDescription());
        report.setGroup(group);
        report.setCreatedAt(LocalDateTime.now());

        reportRepository.save(report);
    }

    public List<Report> getReportsByGroup(
            Long groupId,
            User currentUser) {

        membershipRepository
                .findByUserIdAndGroupId(
                        currentUser.getId(),
                        groupId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "You are not a member of this group"
                        )
                );

        return reportRepository.findByGroupId(groupId);
    }

    @Transactional
    public void deleteReport(
            Long reportId,
            User adminUser) {

        Report report =
                reportRepository.findById(reportId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Report not found"));

        Long groupId =
                report.getGroup().getId();

        Membership actor =
                membershipRepository
                        .findByUserIdAndGroupId(
                                adminUser.getId(),
                                groupId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "You are not a member of this group"));

        if (actor.getRole() != Role.ADMIN) {

            throw new RuntimeException(
                    "Only admins can delete or dismiss reports");
        }

        reportRepository.delete(report);
    }
}