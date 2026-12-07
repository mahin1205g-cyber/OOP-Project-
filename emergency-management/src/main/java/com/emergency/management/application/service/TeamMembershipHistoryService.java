/**
 * CLASS: TeamMembershipHistoryService
 * PURPOSE: Reads durable membership audit events for administrators and a team's appointed leader.
 * OOP CONCEPTS: Encapsulation centralizes team-scope rules; constructor-based dependency injection supplies the
 * repositories and identity service; immutable DTO mapping hides entity persistence details.
 * INTERACTION: AdminRescueTeamController and TeamLeaderController call it; TeamMembershipHistoryRepository stores events.
 * WHY IT EXISTS: Team ownership changes need transparent review without exposing other teams to a leader.
 * বাংলা: Admin সব দলের এবং leader শুধু নিজের দলের membership history দেখতে পারে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.dto.TeamMembershipHistoryResponse;
import com.emergency.management.application.repository.TeamMembershipHistoryRepository;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.shared.exception.BusinessRuleException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamMembershipHistoryService {
    private final TeamMembershipHistoryRepository historyRepository;
    private final RescueTeamRepository teamRepository;
    private final TeamJoinApplicationService joinApplicationService;

    public TeamMembershipHistoryService(TeamMembershipHistoryRepository historyRepository,
            RescueTeamRepository teamRepository, TeamJoinApplicationService joinApplicationService) {
        this.historyRepository = historyRepository;
        this.teamRepository = teamRepository;
        this.joinApplicationService = joinApplicationService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeamMembershipHistoryResponse> forAdmin(Long teamId) {
        RescueTeam team = teamRepository.findById(teamId)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND", "Rescue team was not found."));
        return map(team);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public List<TeamMembershipHistoryResponse> forCurrentLeader() {
        return map(joinApplicationService.requireLeaderTeam());
    }

    private List<TeamMembershipHistoryResponse> map(RescueTeam team) {
        return historyRepository.findAllByTeamOrderByPerformedAtDesc(team).stream().map(event ->
                new TeamMembershipHistoryResponse(event.getId(), event.getMember().getMember().getId(),
                        event.getMember().getMember().getFullName(), event.getMember().getMember().getUsername(),
                        event.getAction(), event.getPerformedBy().getUsername(), event.getPerformedAt(), event.getNote()))
                .toList();
    }
}
