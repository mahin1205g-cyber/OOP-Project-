/**
 * CLASS: RescueTeamController
 * PURPOSE: Provides a rescue account only its team's emergencies and progress update endpoint.
 * OOP CONCEPTS: Encapsulates HTTP routes; constructor-based dependency injection supplies RescueProgressService,
 * which owns the business rules and derives team ownership from the authenticated account.
 * INTERACTION: RescueProgressService derives the team from the logged-in account and validates ownership.
 * WHY IT EXISTS: Rescue staff cannot list other teams' work or change assignment ownership.
 * বাংলা: rescue staff শুধু নিজের দলের emergency দেখে ও progress দেয়।
 */
package com.emergency.management.emergency.controller;

import com.emergency.management.emergency.dto.EmergencyProgressRequest;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.service.RescueProgressService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/rescue-team/emergencies")
@PreAuthorize("hasRole('RESCUE_TEAM')")
public class RescueTeamController {
    private final RescueProgressService rescueProgressService;

    public RescueTeamController(RescueProgressService rescueProgressService) {
        this.rescueProgressService = rescueProgressService;
    }

    @GetMapping
    public List<EmergencyResponse> listAssignedEmergencies() {
        return rescueProgressService.listAssignedEmergencies();
    }

    @PostMapping("/{emergencyId}/accept")
    public EmergencyResponse acceptAssignment(@PathVariable Long emergencyId) {
        return rescueProgressService.accept(emergencyId);
    }

    @PatchMapping("/{emergencyId}/progress")
    public EmergencyResponse updateProgress(@PathVariable Long emergencyId,
                                            @Valid @RequestBody EmergencyProgressRequest request) {
        return rescueProgressService.update(emergencyId, request);
    }
}
