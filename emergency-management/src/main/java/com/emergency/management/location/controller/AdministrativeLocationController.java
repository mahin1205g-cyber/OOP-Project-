/**
 * CLASS: AdministrativeLocationController
 * PURPOSE: Exposes authenticated, read-only cascading location lookup routes to citizens.
 * OOP CONCEPTS: Encapsulates HTTP routing and constructor-injects the AdministrativeLocationService abstraction.
 * INTERACTION: DghsAdministrativeLocationService supplies live options and resolves map points.
 * WHY IT EXISTS: The React form must query a server-side official source without exposing provider configuration.
 * বাংলা: Citizen form-এর জন্য সরকারি location lookup API প্রকাশ করে।
 */
package com.emergency.management.location.controller;

import com.emergency.management.location.dto.AdministrativeAddressDetails;
import com.emergency.management.location.dto.AdministrativeLocationLevel;
import com.emergency.management.location.service.AdministrativeLocationService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/locations")
@PreAuthorize("hasRole('CITIZEN')")
public class AdministrativeLocationController {
    private final AdministrativeLocationService locationService;

    public AdministrativeLocationController(AdministrativeLocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/divisions")
    public List<String> divisions() {
        return find(AdministrativeLocationLevel.DIVISION, null, null, null, null);
    }

    @GetMapping("/districts")
    public List<String> districts(@RequestParam @NotBlank @Size(max = 255) String division) {
        return find(AdministrativeLocationLevel.DISTRICT, division, null, null, null);
    }

    @GetMapping("/upazilas")
    public List<String> upazilas(@RequestParam @NotBlank @Size(max = 255) String division,
                                @RequestParam @NotBlank @Size(max = 255) String district) {
        return find(AdministrativeLocationLevel.UPAZILA, division, district, null, null);
    }

    @GetMapping("/unions")
    public List<String> unions(@RequestParam @NotBlank @Size(max = 255) String division,
                              @RequestParam @NotBlank @Size(max = 255) String district,
                              @RequestParam @NotBlank @Size(max = 255) String upazila) {
        return find(AdministrativeLocationLevel.UNION, division, district, upazila, null);
    }

    @GetMapping("/wards")
    public List<String> wards(@RequestParam @NotBlank @Size(max = 255) String division,
                             @RequestParam @NotBlank @Size(max = 255) String district,
                             @RequestParam(required = false) @Size(max = 255) String upazila,
                             @RequestParam(required = false) @Size(max = 255) String union) {
        return find(AdministrativeLocationLevel.WARD, division, district, upazila, union);
    }

    @GetMapping("/resolve")
    public AdministrativeAddressDetails resolve(@RequestParam double latitude, @RequestParam double longitude) {
        return locationService.resolvePoint(latitude, longitude);
    }

    private List<String> find(AdministrativeLocationLevel level, String division,
                              String district, String upazila, String union) {
        return locationService.findOptions(level, division, district, upazila, union);
    }
}
