/**
 * CLASS: AdminApplicationController
 * PURPOSE: Exposes ADMIN-only review routes for rescue-team proposals.
 * OOP CONCEPTS: Encapsulation separates routing from business rules; constructor-based dependency injection supplies the review service.
 * INTERACTION: RescueTeamApplicationService validates state, current admin identity and team capacity.
 * WHY IT EXISTS: Only an authenticated administrator may approve or reject a proposed team.
 * বাংলা: rescue team proposal-এর review endpoint শুধু ADMIN-এর জন্য প্রকাশ করে।
 */
package com.emergency.management.application.controller;

import com.emergency.management.application.dto.ApplicationDecisionRequest;
import com.emergency.management.application.dto.RescueTeamApplicationResponse;
import com.emergency.management.application.service.RescueTeamApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/applications/rescue-teams")
@PreAuthorize("hasRole('ADMIN')")
public class AdminApplicationController {
    private final RescueTeamApplicationService service;

    public AdminApplicationController(RescueTeamApplicationService service) { this.service = service; }

    @GetMapping
    public List<RescueTeamApplicationResponse> pending() { return service.pending(); }

    @PostMapping("/{id}/approve")
    public RescueTeamApplicationResponse approve(@PathVariable Long id) { return service.approve(id); }

    @PostMapping("/{id}/reject")
    public RescueTeamApplicationResponse reject(@PathVariable Long id,
            @Valid @RequestBody ApplicationDecisionRequest request) { return service.reject(id, request); }
}
