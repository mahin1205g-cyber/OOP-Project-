/**
 * CLASS: RescueTeamManagementService
 * PURPOSE: Creates and manages persisted rescue teams, member accounts, activation, and availability.
 * OOP CONCEPTS: Encapsulation centralizes domain policy; constructor-based dependency injection supplies repositories and BCrypt;
 * RescueTeam and RescueTeamMember domain methods model state changes; transactions keep capacity rules atomic.
 * INTERACTION: AdminRescueTeamController delegates here; repositories enforce database-backed uniqueness/capacity;
 * EmergencyRepository prevents taking teams offline while they have active assignments.
 * WHY IT EXISTS: Administrators manage teams with a minimum of five and maximum of thirty active members.
 * বাংলা: admin-এর team/member management, capacity, leader, activation এবং availability নিয়ন্ত্রণ করে।
 */
package com.emergency.management.rescue.service;

import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.application.domain.MembershipHistoryAction;
import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.application.repository.TeamMembershipHistoryRepository;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.domain.TeamAvailabilityStatus;
import com.emergency.management.rescue.dto.CreateRescueTeamRequest;
import com.emergency.management.rescue.dto.RegisterRescueTeamMemberRequest;
import com.emergency.management.rescue.dto.RescueTeamCapacityResponse;
import com.emergency.management.rescue.dto.RescueTeamManagementResponse;
import com.emergency.management.rescue.dto.RescueTeamMemberResponse;
import com.emergency.management.rescue.dto.TeamActivationRequest;
import com.emergency.management.rescue.dto.TeamAvailabilityRequest;
import com.emergency.management.rescue.dto.TeamActiveAssignmentResponse;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.rescue.repository.TeamCapacityGuardRepository;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RescueTeamManagementService {
    private static final int MAX_TEAMS = 20;
    private static final int MAX_MEMBERS_PER_TEAM = 30;
    private static final Integer CAPACITY_LOCK_ID = 1;
    private static final List<EmergencyStatus> ACTIVE_EMERGENCY_STATUSES = List.of(
            EmergencyStatus.ASSIGNED, EmergencyStatus.ACCEPTED, EmergencyStatus.IN_PROGRESS);

    private final RescueTeamRepository teamRepository;
    private final RescueTeamMemberRepository memberRepository;
    private final TeamCapacityGuardRepository capacityGuardRepository;
    private final UserRepository userRepository;
    private final EmergencyRepository emergencyRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeamMembershipHistoryRepository membershipHistoryRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public RescueTeamManagementService(RescueTeamRepository teamRepository,
                                      RescueTeamMemberRepository memberRepository,
                                      TeamCapacityGuardRepository capacityGuardRepository,
                                      UserRepository userRepository,
                                      EmergencyRepository emergencyRepository,
                                      PasswordEncoder passwordEncoder,
                                      TeamMembershipHistoryRepository membershipHistoryRepository,
                                      AuthenticatedUserService authenticatedUserService) {
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        this.capacityGuardRepository = capacityGuardRepository;
        this.userRepository = userRepository;
        this.emergencyRepository = emergencyRepository;
        this.passwordEncoder = passwordEncoder;
        this.membershipHistoryRepository = membershipHistoryRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamCapacityResponse capacity() {
        return new RescueTeamCapacityResponse(teamRepository.count(), userRepository.countByRole(Role.RESCUE_TEAM),
                teamRepository.countByActiveTrue(),
                teamRepository.countByActiveTrueAndAvailabilityStatus(TeamAvailabilityStatus.AVAILABLE),
                teamRepository.countByActiveTrueAndAvailabilityStatus(TeamAvailabilityStatus.BUSY));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<RescueTeamManagementResponse> listTeams() {
        return teamRepository.findAllByOrderByIdAsc().stream().map(this::toManagementResponse).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamManagementResponse createTeam(CreateRescueTeamRequest request) {
        // The guard row prevents simultaneous admin requests from both consuming the final team slot.
        lockCapacity();
        if (teamRepository.count() >= MAX_TEAMS) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_CAPACITY_REACHED",
                    "The system already has the maximum of 20 rescue teams.");
        }
        if (teamRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NAME_TAKEN", "This rescue team name is already in use.");
        }
        RescueTeam team = teamRepository.save(new RescueTeam(request.name().trim(), request.district().trim()));
        return toManagementResponse(team);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamManagementResponse registerMember(Long teamId, RegisterRescueTeamMemberRequest request) {
        // Account creation and team linking share this transaction so a failed link cannot leave a partial member.
        lockCapacity();
        RescueTeam team = requireTeamForUpdate(teamId);
        if (memberRepository.countByTeamAndActiveTrue(team) >= MAX_MEMBERS_PER_TEAM) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_MEMBER_CAPACITY_REACHED",
                    "A rescue team can have at most thirty active members.");
        }

        String username = request.username().trim().toLowerCase(Locale.ROOT);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String mobile = normalizeMobile(request.mobileNumber());
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "USERNAME_TAKEN", "This username is already in use.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "EMAIL_TAKEN", "This email is already in use.");
        }
        if (userRepository.existsByMobileNumber(mobile)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MOBILE_TAKEN", "This mobile number is already in use.");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG",
                    "Password must be at most 72 UTF-8 bytes.");
        }

        AppUser member = userRepository.saveAndFlush(new AppUser(username, request.fullName().trim(), email, mobile,
                passwordEncoder.encode(request.password()), Role.RESCUE_TEAM));
        RescueTeamMember membership = new RescueTeamMember(team, member);
        if (memberRepository.hasActiveMembershipOnOtherTeam(member, teamId)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "A rescue member can belong to only one active team at a time.");
        }
        membership.activate();
        memberRepository.saveAndFlush(membership);
        team.addMember(membership);
        teamRepository.save(team);
        membershipHistoryRepository.save(new TeamMembershipHistory(team, membership,
                authenticatedUserService.requireCurrentUser(), MembershipHistoryAction.JOINED,
                "Member account registered by an administrator."));
        return toManagementResponse(team);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamManagementResponse removeMember(Long teamId, Long memberId) {
        AppUser admin = authenticatedUserService.requireCurrentUser();
        RescueTeam team = requireTeamForUpdate(teamId);
        RescueTeamMember member = memberRepository.findByIdAndTeam(memberId, team)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "TEAM_MEMBER_NOT_FOUND",
                        "Team member was not found."));
        if (!member.isActive()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_MEMBER_INACTIVE",
                    "This member is already inactive.");
        }
        if (member.getId().equals(team.getLeaderMemberId())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_LEADER_CANNOT_BE_REMOVED",
                    "Appoint another team leader before removing the current leader.");
        }
        if (team.isActive() && memberRepository.countByTeamAndActiveTrue(team) <= 5) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_REQUIRES_FIVE_MEMBERS",
                    "An active team must retain at least five active members.");
        }

        member.deactivate();
        team.removeMember(member);
        team.refreshMembershipStatus();
        teamRepository.save(team);
        membershipHistoryRepository.save(new TeamMembershipHistory(team, member, admin,
                MembershipHistoryAction.REMOVED, "Member removed by an administrator."));
        return toManagementResponse(team);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamManagementResponse setActivation(Long teamId, TeamActivationRequest request) {
        // Serialize activations before checking overlapping active memberships and the five-to-thirty member limit.
        lockCapacity();
        RescueTeam team = requireTeamForUpdate(teamId);
        ArrayList<RescueTeamMember> members = new ArrayList<>(memberRepository.findAllByTeamOrderByIdAsc(team));

        if (request.active()) {
            if (request.leaderMemberId() == null) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "TEAM_LEADER_REQUIRED",
                        "Choose the team leader from the registered team members.");
            }
            ArrayList<RescueTeamMember> eligibleMembers = new ArrayList<>();
            for (RescueTeamMember member : members) {
                if (member.getMember().isEnabled() && member.getMember().getRole() == Role.RESCUE_TEAM
                        && !memberRepository.hasActiveMembershipOnOtherTeam(member.getMember(), teamId)
                        && eligibleMembers.size() < MAX_MEMBERS_PER_TEAM) {
                    member.activate();
                    eligibleMembers.add(member);
                }
            }
            if (eligibleMembers.size() < 5) {
                throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_REQUIRES_FIVE_MEMBERS",
                        "At least five eligible rescue members are required before activating this team.");
            }
            RescueTeamMember leader = eligibleMembers.stream()
                    .filter(member -> member.getId().equals(request.leaderMemberId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleException(HttpStatus.BAD_REQUEST, "INVALID_TEAM_LEADER",
                            "The selected leader must be one of this team's registered members."));
            boolean leaderChanged = !leader.getId().equals(team.getLeaderMemberId());
            team.activate(leader);
            if (leaderChanged) {
                membershipHistoryRepository.save(new TeamMembershipHistory(team, leader,
                        authenticatedUserService.requireCurrentUser(), MembershipHistoryAction.LEADER_APPOINTED,
                        "Leader appointed by an administrator during team activation."));
            }
        } else {
            if (activeAssignmentCount(team) > 0) {
                throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_HAS_ACTIVE_ASSIGNMENTS",
                        "Resolve or reassign the team's active emergencies before deactivating it.");
            }
            team.deactivate();
        }
        teamRepository.save(team);
        return toManagementResponse(team);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamManagementResponse setAvailability(Long teamId, TeamAvailabilityRequest request) {
        lockCapacity();
        RescueTeam team = requireTeamForUpdate(teamId);
        if (!team.isActive()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NOT_ACTIVE",
                    "Activate the team before changing its availability.");
        }
        if (request.status() == TeamAvailabilityStatus.BUSY) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "BUSY_STATUS_IS_SYSTEM_MANAGED",
                    "BUSY is managed automatically while the team has an active emergency assignment.");
        }
        if (activeAssignmentCount(team) > 0) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_HAS_ACTIVE_ASSIGNMENTS",
                    "Resolve or reassign the team's active emergencies before changing availability.");
        }
        if (request.status() == TeamAvailabilityStatus.AVAILABLE) {
            team.markAvailable();
        } else {
            team.markUnavailable();
        }
        return toManagementResponse(teamRepository.save(team));
    }

    /** Maps private persistence entities into admin-safe member and team views. */
    public RescueTeamManagementResponse toManagementResponse(RescueTeam team) {
        List<RescueTeamMemberResponse> members = memberRepository.findAllByTeamOrderByIdAsc(team).stream()
                .map(member -> toMemberResponse(member, team.getLeaderMemberId()))
                .toList();
        String leaderName = members.stream()
                .filter(RescueTeamMemberResponse::teamLeader)
                .map(RescueTeamMemberResponse::fullName)
                .findFirst().orElse(null);
        int activeMemberCount = (int) members.stream().filter(RescueTeamMemberResponse::active).count();
        return new RescueTeamManagementResponse(team.getId(), team.getName(), team.getDistrict(), team.getDescription(),
                team.isActive(), team.isEligible(), team.getTeamStatus(), activeMemberCount, 30,
                team.getAvailabilityStatus(), team.getLeaderMemberId(), leaderName,
                activeAssignmentCount(team), members, activeAssignments(team));
    }

    private List<TeamActiveAssignmentResponse> activeAssignments(RescueTeam team) {
        return emergencyRepository.findAllByAssignedTeamOrderBySubmittedAtDesc(team).stream()
                .filter(emergency -> ACTIVE_EMERGENCY_STATUSES.contains(emergency.getStatus()))
                .map(emergency -> new TeamActiveAssignmentResponse(emergency.getId(), emergency.getTitle(),
                        emergency.getStatus(), emergency.getPriority(), emergency.getSubmittedAt()))
                .toList();
    }

    private RescueTeamMemberResponse toMemberResponse(RescueTeamMember member, Long leaderMemberId) {
        AppUser user = member.getMember();
        return new RescueTeamMemberResponse(member.getId(), user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getMobileNumber(), member.isActive(),
                leaderMemberId != null && leaderMemberId.equals(member.getId()));
    }

    private long activeAssignmentCount(RescueTeam team) {
        return emergencyRepository.countByAssignedTeamAndStatusIn(team, ACTIVE_EMERGENCY_STATUSES);
    }

    private void lockCapacity() {
        // This persisted singleton lock works even when no team rows exist yet.
        capacityGuardRepository.findByIdForUpdate(CAPACITY_LOCK_ID)
                .orElseThrow(() -> new IllegalStateException("Rescue team capacity guard row is missing."));
    }

    private RescueTeam requireTeamForUpdate(Long teamId) {
        return teamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
    }

    private String normalizeMobile(String mobile) {
        String compact = mobile.replace(" ", "").replace("-", "");
        if (compact.startsWith("+880")) return compact;
        if (compact.startsWith("880")) return "+" + compact;
        return "+88" + compact;
    }
}
