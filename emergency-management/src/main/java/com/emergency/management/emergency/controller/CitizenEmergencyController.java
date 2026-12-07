/**
 * CLASS: CitizenEmergencyController
 * PURPOSE: Exposes report creation and own-report listing to authenticated citizens.
 * OOP CONCEPTS: Encapsulates HTTP routing; delegates business rules through constructor-injected service abstraction.
 * INTERACTION: EmergencyReportService obtains the citizen from SecurityContext and performs persistence.
 * WHY IT EXISTS: Citizens can submit and track their own report without choosing an owner or rescue team.
 * বাংলা: citizen-এর emergency report submit ও নিজের report list-এর endpoint।
 */
package com.emergency.management.emergency.controller;

import com.emergency.management.emergency.dto.CitizenEmergencyRequest;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.dto.EmergencyTrackingResponse;
import com.emergency.management.emergency.service.EmergencyReportService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/citizen/emergencies")
@PreAuthorize("hasRole('CITIZEN')")
public class CitizenEmergencyController {
    private final EmergencyReportService emergencyReportService;

    public CitizenEmergencyController(EmergencyReportService emergencyReportService) {
        this.emergencyReportService = emergencyReportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmergencyResponse submit(@Valid @RequestBody CitizenEmergencyRequest request) {
        return emergencyReportService.submit(request);
    }

    @GetMapping
    public List<EmergencyResponse> listOwnReports() {
        return emergencyReportService.listOwnReports();
    }

    @GetMapping("/{emergencyId}/tracking")
    public EmergencyTrackingResponse tracking(@PathVariable Long emergencyId) {
        return emergencyReportService.getOwnTracking(emergencyId);
    }
}
