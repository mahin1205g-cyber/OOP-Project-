/**
 * CLASS: PublicApplicationController
 * PURPOSE: Exposes public rescue-team application submission and a limited team chooser.
 * OOP CONCEPTS: Encapsulation keeps HTTP routing small; constructor-based dependency injection supplies application services;
 * immutable DTOs separate untrusted input from JPA entities.
 * INTERACTION: React auth pages call these routes; Admin controllers review rescue-team applications later.
 * WHY IT EXISTS: Rescue applicants need a persisted request flow while public requests cannot select account roles.
 * বাংলা: public application submit ও join করার জন্য সীমিত team list API প্রকাশ করে।
 */
package com.emergency.management.application.controller;

import com.emergency.management.application.dto.RescueTeamApplicationRequest;
import com.emergency.management.application.dto.TeamJoinApplicationRequest;
import com.emergency.management.application.service.RescueTeamApplicationService;
import com.emergency.management.application.service.TeamJoinApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/applications")
public class PublicApplicationController {
    private final RescueTeamApplicationService teamApplications;
    private final TeamJoinApplicationService joinApplications;

    public PublicApplicationController(RescueTeamApplicationService teamApplications,
            TeamJoinApplicationService joinApplications) {
        this.teamApplications = teamApplications;
        this.joinApplications = joinApplications;
    }

    @PostMapping("/rescue-team")
    public ResponseEntity<Void> submitRescueTeam(@Valid @RequestBody RescueTeamApplicationRequest request) {
        teamApplications.submit(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @GetMapping("/teams")
    public ResponseEntity<?> availableTeams() {
        return ResponseEntity.ok(teamApplications.availableForJoining());
    }

    @PostMapping("/team-join")
    public ResponseEntity<Void> submitTeamJoin(@Valid @RequestBody TeamJoinApplicationRequest request) {
        joinApplications.submit(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
