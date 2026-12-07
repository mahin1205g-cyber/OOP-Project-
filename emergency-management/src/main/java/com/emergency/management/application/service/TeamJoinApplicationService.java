/**
 * CLASS: TeamJoinApplicationService
 * PURPOSE: Accepts public team applications and lets only the selected team leader decide them.
 * OOP CONCEPTS: Encapsulation owns team-scoped authorization and capacity; constructor-based dependency injection supplies
 * repositories, identity and account factory; a transaction coordinates account, membership, status and audit writes.
 * INTERACTION: PublicApplicationController submits; TeamLeaderController reviews; RescueTeam owns its ArrayList membership.
 * WHY IT EXISTS: A client-selected team ID must never grant team membership without that team leader's approval.
 * বাংলা: selected team-এর leader-ই join application approve/reject করতে পারে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.domain.ApplicationStatus;
import com.emergency.management.application.domain.MembershipHistoryAction;
import com.emergency.management.application.domain.TeamJoinApplication;
import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.application.dto.ApplicationDecisionRequest;
import com.emergency.management.application.dto.TeamJoinApplicationRequest;
import com.emergency.management.application.dto.TeamJoinApplicationResponse;
import com.emergency.management.application.repository.TeamJoinApplicationRepository;
import com.emergency.management.application.repository.TeamMembershipHistoryRepository;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.service.NotificationService;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.domain.TeamLifecycleStatus;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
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
public class TeamJoinApplicationService {
    private static final int MAX_MEMBERS = 30;
    private final TeamJoinApplicationRepository applicationRepository;
    private final RescueTeamRepository teamRepository;
    private final RescueTeamMemberRepository memberRepository;
    private final TeamMembershipHistoryRepository historyRepository;
    private final ApplicationAccountFactory accountFactory;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationService notificationService;

    public TeamJoinApplicationService(TeamJoinApplicationRepository applicationRepository,
            RescueTeamRepository teamRepository, RescueTeamMemberRepository memberRepository,
            TeamMembershipHistoryRepository historyRepository, ApplicationAccountFactory accountFactory,
            AuthenticatedUserService authenticatedUserService,
            NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        this.historyRepository = historyRepository;
        this.accountFactory = accountFactory;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationService = notificationService;
    }

    @Transactional
    public void submit(TeamJoinApplicationRequest request) {
        RescueTeam team = teamRepository.findByIdForUpdate(request.teamId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
        if (team.getTeamStatus() == TeamLifecycleStatus.INACTIVE) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NOT_ACCEPTING_MEMBERS",
                    "This rescue team is not accepting membership requests.");
        }
        if (team.activeMemberCount() >= MAX_MEMBERS) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_MEMBER_CAPACITY_REACHED",
                    "This rescue team already has thirty active members.");
        }
        if (applicationRepository.existsByTeamAndEmailIgnoreCaseAndStatus(team, request.email(), ApplicationStatus.PENDING)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_ALREADY_PENDING",
                    "A pending application already exists for this email and team.");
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
                    "An active rescue member can belong to only one team at a time.");
        }
        TeamJoinApplication application = new TeamJoinApplication(request.fullName().trim(),
                candidate.username(), candidate.email(), candidate.mobileNumber(), candidate.passwordHash(),
                request.reason().trim(), team, candidate.existingAccount());
        applicationRepository.save(application);
        if (team.getAccount() != null) {
            notificationService.notifyUser(team.getAccount(), NotificationType.TEAM_JOIN_APPLICATION_SUBMITTED,
                    "Team membership request", "A new member application is waiting for your review.", null);
        }
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public List<TeamJoinApplicationResponse> pendingForCurrentLeader() {
        RescueTeam team = requireLeaderTeam();
        return applicationRepository.findAllByTeamAndStatusOrderBySubmittedAtAsc(team, ApplicationStatus.PENDING)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public TeamJoinApplicationResponse approve(Long id) {
        RescueTeam team = requireLeaderTeam();
        AppUser leader = authenticatedUserService.requireCurrentUser();
        TeamJoinApplication application = requirePending(id);
        if (!application.getTeam().getId().equals(team.getId())) throw forbiddenTeam();
        team = teamRepository.findByIdForUpdate(team.getId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND", "Rescue team was not found."));
        if (team.activeMemberCount() >= MAX_MEMBERS) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_MEMBER_CAPACITY_REACHED",
                    "The team already has thirty active members.");
        }
        if (team.getTeamStatus() == TeamLifecycleStatus.INACTIVE) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NOT_ACCEPTING_MEMBERS",
                    "This rescue team is inactive.");
        }
        AppUser account = accountFactory.createApprovedAccount(application, Role.RESCUE_TEAM);
        if (memberRepository.findByMemberAndActiveTrue(account).isPresent()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "This applicant is already an active member of another team.");
        }
        RescueTeamMember member = memberRepository.findByTeamAndMember(team, account).orElse(null);
        if (member == null) member = new RescueTeamMember(team, account);
        if (member.isActive()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "This applicant is already an active member of the selected team.");
        }
        member.activate();
        memberRepository.saveAndFlush(member);
        team.addMember(member);
        team.refreshMembershipStatus();
        teamRepository.save(team);
        historyRepository.save(new TeamMembershipHistory(team, member, leader, MembershipHistoryAction.JOINED,
                "Member account and team membership created after leader approval."));
        application.approve(leader, account);
        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public TeamJoinApplicationResponse reject(Long id, ApplicationDecisionRequest request) {
        RescueTeam team = requireLeaderTeam();
        AppUser leader = authenticatedUserService.requireCurrentUser();
        TeamJoinApplication application = requirePending(id);
        if (!application.getTeam().getId().equals(team.getId())) throw forbiddenTeam();
        application.reject(leader, request.reason());
        return toResponse(applicationRepository.save(application));
    }

    /** Resolves the current active membership and requires its persisted id to match the team's leader id. */
    public RescueTeam requireLeaderTeam() {
        AppUser leader = authenticatedUserService.requireCurrentUser();
        RescueTeamMember membership = memberRepository.findByMemberAndActiveTrue(leader)
                .orElseThrow(this::forbiddenTeam);
        if (!membership.getId().equals(membership.getTeam().getLeaderMemberId())) throw forbiddenTeam();
        return membership.getTeam();
    }

    private TeamJoinApplication requirePending(Long id) {
        TeamJoinApplication application = applicationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND",
                        "Team membership application was not found."));
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_ALREADY_REVIEWED",
                    "This application has already been reviewed.");
        }
        return application;
    }

    private BusinessRuleException forbiddenTeam() {
        return new BusinessRuleException(HttpStatus.FORBIDDEN, "TEAM_LEADER_REQUIRED",
                "Only the appointed leader can manage membership for their own team.");
    }

    private TeamJoinApplicationResponse toResponse(TeamJoinApplication application) {
        return new TeamJoinApplicationResponse(application.getId(), application.getTeam().getId(),
                application.getTeam().getName(), application.getFullName(), application.getUsername(),
                application.getEmail(), application.getMobileNumber(), application.getReason(),
                application.getStatus(), application.getSubmittedAt(), application.getRejectionReason());
    }
}
