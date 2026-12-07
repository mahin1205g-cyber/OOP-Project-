/**
 * CLASS: RescueTeamApplicationService
 * PURPOSE: Persists public rescue team proposals and creates a real team with its applicant as leader on approval.
 * OOP CONCEPTS: Encapsulation centralizes review/capacity rules; constructor-based dependency injection supplies
 * persistence, account, notification and membership collaborators; a transaction makes approval atomic.
 * INTERACTION: Public and Admin controllers call this service; RescueTeam and RescueTeamMember own lifecycle state.
 * WHY IT EXISTS: Teams and rescue accounts must not be created from unreviewed public input.
 * বাংলা: team proposal review করে approve হলে team ও leader account এক transaction-এ তৈরি করে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.domain.ApplicationStatus;
import com.emergency.management.application.domain.MembershipHistoryAction;
import com.emergency.management.application.domain.RescueTeamApplication;
import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.application.dto.ApplicationDecisionRequest;
import com.emergency.management.application.dto.AvailableRescueTeamResponse;
import com.emergency.management.application.dto.RescueTeamApplicationRequest;
import com.emergency.management.application.dto.RescueTeamApplicationResponse;
import com.emergency.management.application.repository.RescueTeamApplicationRepository;
import com.emergency.management.application.repository.TeamMembershipHistoryRepository;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.service.NotificationService;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.domain.TeamLifecycleStatus;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.rescue.repository.TeamCapacityGuardRepository;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RescueTeamApplicationService {
    private static final int MAX_TEAMS = 20;
    private static final int MAX_ACTIVE_MEMBERS = 30;
    private final RescueTeamApplicationRepository applicationRepository;
    private final RescueTeamRepository teamRepository;
    private final RescueTeamMemberRepository memberRepository;
    private final TeamCapacityGuardRepository capacityGuardRepository;
    private final TeamMembershipHistoryRepository membershipHistoryRepository;
    private final ApplicationAccountFactory accountFactory;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationService notificationService;

    public RescueTeamApplicationService(RescueTeamApplicationRepository applicationRepository,
            RescueTeamRepository teamRepository, RescueTeamMemberRepository memberRepository,
            TeamCapacityGuardRepository capacityGuardRepository, TeamMembershipHistoryRepository membershipHistoryRepository,
            ApplicationAccountFactory accountFactory, AuthenticatedUserService authenticatedUserService,
            NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        this.capacityGuardRepository = capacityGuardRepository;
        this.membershipHistoryRepository = membershipHistoryRepository;
        this.accountFactory = accountFactory;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationService = notificationService;
    }

    @Transactional
    public void submit(RescueTeamApplicationRequest request) {
        String teamName = request.proposedTeamName().trim();
        if (teamRepository.existsByNameIgnoreCase(teamName)
                || applicationRepository.existsByProposedTeamNameIgnoreCaseAndStatus(teamName, ApplicationStatus.PENDING)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NAME_TAKEN", "This rescue team name is already in use.");
        }
        String username = accountFactory.normalizeUsername(request.username());
        String email = accountFactory.normalizeEmail(request.email());
        String mobile = accountFactory.normalizeMobile(request.mobileNumber());
        if (applicationRepository.existsByUsernameIgnoreCaseAndStatus(username, ApplicationStatus.PENDING)
                || applicationRepository.existsByEmailIgnoreCaseAndStatus(email, ApplicationStatus.PENDING)
                || applicationRepository.existsByMobileNumberAndStatus(mobile, ApplicationStatus.PENDING)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_IDENTITY_PENDING",
                    "An application with this username, email, or mobile number is already pending.");
        }
        ApplicationAccountCandidate candidate = accountFactory.prepareApplicant(request.fullName(), request.username(),
                request.email(), request.mobileNumber(), request.password(), Role.RESCUE_TEAM);
        if (candidate.existingAccount() != null && memberRepository.findByMemberAndActiveTrue(candidate.existingAccount()).isPresent()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "An active rescue member cannot submit another team application.");
        }
        RescueTeamApplication application = new RescueTeamApplication(request.fullName().trim(),
                candidate.username(), candidate.email(), candidate.mobileNumber(), candidate.passwordHash(),
                request.reason().trim(), teamName, request.district().trim(), request.teamDescription().trim(),
                request.leaderInformation().trim(), candidate.existingAccount());
        applicationRepository.save(application);
        notificationService.notifyRole(Role.ADMIN, NotificationType.RESCUE_TEAM_APPLICATION_SUBMITTED,
                "Rescue team application received", "A new rescue team proposal is waiting for review.", null);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<RescueTeamApplicationResponse> pending() {
        return applicationRepository.findAllByStatusOrderBySubmittedAtAsc(ApplicationStatus.PENDING)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamApplicationResponse approve(Long id) {
        AppUser reviewer = authenticatedUserService.requireCurrentUser();
        lockCapacity();
        RescueTeamApplication application = requirePending(id);
        if (teamRepository.count() >= MAX_TEAMS) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_CAPACITY_REACHED", "The system already has the maximum of 20 teams.");
        }
        if (teamRepository.existsByNameIgnoreCase(application.getProposedTeamName())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NAME_TAKEN", "This rescue team name is already in use.");
        }
        AppUser leader = accountFactory.createApprovedAccount(application, Role.RESCUE_TEAM);
        if (memberRepository.findByMemberAndActiveTrue(leader).isPresent()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "The proposed team leader is already an active member of another team.");
        }
        RescueTeam team = teamRepository.saveAndFlush(new RescueTeam(application.getProposedTeamName(),
                application.getDistrict(), application.getTeamDescription()));
        RescueTeamMember member = new RescueTeamMember(team, leader);
        member.activate();
        memberRepository.saveAndFlush(member);
        team.addMember(member);
        team.appointLeader(member);
        teamRepository.save(team);
        membershipHistoryRepository.save(new TeamMembershipHistory(team, member, reviewer,
                MembershipHistoryAction.JOINED, "Initial team leader account created after team application approval."));
        membershipHistoryRepository.save(new TeamMembershipHistory(team, member, reviewer,
                MembershipHistoryAction.LEADER_APPOINTED, "Applicant appointed as the initial team leader."));
        application.approve(reviewer, leader);
        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamApplicationResponse reject(Long id, ApplicationDecisionRequest request) {
        RescueTeamApplication application = requirePending(id);
        application.reject(authenticatedUserService.requireCurrentUser(), request.reason());
        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<AvailableRescueTeamResponse> availableForJoining() {
        return teamRepository.findAllByTeamStatusInOrderByDistrictAscNameAsc(
                        List.of(TeamLifecycleStatus.ACTIVE, TeamLifecycleStatus.NEEDS_MEMBERS)).stream()
                .filter(team -> team.activeMemberCount() < MAX_ACTIVE_MEMBERS)
                .map(team -> new AvailableRescueTeamResponse(team.getId(), team.getName(), team.getDistrict(),
                        team.getTeamStatus(), team.activeMemberCount(), MAX_ACTIVE_MEMBERS))
                .toList();
    }

    private RescueTeamApplication requirePending(Long id) {
        RescueTeamApplication application = applicationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND",
                        "Rescue team application was not found."));
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_ALREADY_REVIEWED",
                    "This application has already been reviewed.");
        }
        return application;
    }

    private void lockCapacity() {
        capacityGuardRepository.findByIdForUpdate(1)
                .orElseThrow(() -> new IllegalStateException("Rescue team capacity guard row is missing."));
    }

    private RescueTeamApplicationResponse toResponse(RescueTeamApplication application) {
        return new RescueTeamApplicationResponse(application.getId(), application.getFullName(), application.getUsername(),
                application.getEmail(), application.getMobileNumber(), application.getReason(), application.getStatus(),
                application.getSubmittedAt(), application.getRejectionReason(), application.getProposedTeamName(),
                application.getDistrict(), application.getTeamDescription(), application.getLeaderInformation());
    }
}
