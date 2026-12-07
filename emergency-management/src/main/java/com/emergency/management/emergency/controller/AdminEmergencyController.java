/**
 * CLASS: AdminEmergencyController
 * PURPOSE: Exposes admin-only review, eligible-team lookup, and assignment management endpoints.
 * OOP CONCEPTS: Encapsulates routing; constructor-based dependency injection supplies separate review and assignment
 * services so each class has one responsibility.
 * INTERACTION: Service-level role checks repeat the URL policy; assignment actor is read from SecurityContext.
 * WHY IT EXISTS: Hiding assignment controls in React cannot replace backend authorization.
 * বাংলা: admin-only review এবং rescue team assignment API প্রকাশ করে।
 */
package com.emergency.management.emergency.controller;

import com.emergency.management.assignment.dto.AssignmentHistoryResponse;
import com.emergency.management.assignment.dto.AssignmentRequest;
import com.emergency.management.assignment.service.EmergencyAssignmentService;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.dto.AdminEmergencyDetailsResponse;
import com.emergency.management.emergency.dto.AdminEmergencyQueueItem;
import com.emergency.management.emergency.dto.PriorityUpdateRequest;
import com.emergency.management.emergency.dto.RejectionRequest;
import com.emergency.management.emergency.service.AdminEmergencyService;
import com.emergency.management.rescue.dto.RescueTeamResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;


@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEmergencyController {
    private final AdminEmergencyService adminEmergencyService;
    private final EmergencyAssignmentService assignmentService;

    public AdminEmergencyController(AdminEmergencyService adminEmergencyService,
                                    EmergencyAssignmentService assignmentService) {
        this.adminEmergencyService = adminEmergencyService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/emergencies")
    public List<AdminEmergencyQueueItem> listEmergencies(
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) String q) {
        return adminEmergencyService.listAll(status, q);
    }

    @GetMapping("/emergencies/{emergencyId}")
    public AdminEmergencyDetailsResponse emergencyDetails(@PathVariable Long emergencyId) {
        return adminEmergencyService.details(emergencyId);
    }

    @PostMapping("/emergencies/{emergencyId}/approve")
    public EmergencyResponse approve(@PathVariable Long emergencyId) {
        return adminEmergencyService.approve(emergencyId);
    }

    @PostMapping("/emergencies/{emergencyId}/reject")
    public EmergencyResponse reject(@PathVariable Long emergencyId, @Valid @RequestBody RejectionRequest request) {
        return adminEmergencyService.reject(emergencyId, request);
    }

    @PatchMapping("/emergencies/{emergencyId}/priority")
    public EmergencyResponse updatePriority(@PathVariable Long emergencyId,
                                            @Valid @RequestBody PriorityUpdateRequest request) {
        return adminEmergencyService.updatePriority(emergencyId, request);
    }

    @GetMapping("/rescue-teams/eligible")
    public List<RescueTeamResponse> listEligibleTeams() {
        return assignmentService.listEligibleTeams();
    }

    @PostMapping("/emergencies/{emergencyId}/assignment")
    public EmergencyResponse assign(@PathVariable Long emergencyId,
                                    @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.assign(emergencyId, request);
    }

    @PutMapping("/emergencies/{emergencyId}/assignment")
    public EmergencyResponse reassign(@PathVariable Long emergencyId,
                                      @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.reassign(emergencyId, request);
    }

    @DeleteMapping("/emergencies/{emergencyId}/assignment")
    public EmergencyResponse cancel(@PathVariable Long emergencyId) {
        return assignmentService.cancel(emergencyId);
    }

    @GetMapping("/emergencies/{emergencyId}/assignment-history")
    public List<AssignmentHistoryResponse> assignmentHistory(@PathVariable Long emergencyId) {
        return assignmentService.history(emergencyId);
    }
}
