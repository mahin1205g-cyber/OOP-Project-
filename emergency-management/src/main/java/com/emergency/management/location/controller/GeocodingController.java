/**
 * CLASS: GeocodingController
 * PURPOSE: Exposes authenticated citizen endpoints for explicit place search and selected-point lookup.
 * OOP CONCEPTS: Encapsulates HTTP mapping and constructor-injects the GeocodingService abstraction.
 * INTERACTION: NominatimGeocodingService supplies real, Bangladesh-validated result records.
 * WHY IT EXISTS: The frontend does not call or simulate a geocoder directly.
 * বাংলা: citizen map-এর search ও reverse-geocoding API route প্রকাশ করে।
 */
package com.emergency.management.location.controller;

import com.emergency.management.location.dto.GeocodingResult;
import com.emergency.management.location.service.GeocodingService;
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
@RequestMapping("/api/geocoding")
@PreAuthorize("hasRole('CITIZEN')")
public class GeocodingController {
    private final GeocodingService geocodingService;

    public GeocodingController(GeocodingService geocodingService) {
        this.geocodingService = geocodingService;
    }

    @GetMapping("/search")
    public List<GeocodingResult> search(@RequestParam @NotBlank @Size(min = 3, max = 160) String query,
                                        @RequestParam(defaultValue = "en") String language) {
        return geocodingService.searchBangladesh(query, language);
    }

    @GetMapping("/reverse")
    public GeocodingResult reverse(@RequestParam double latitude,
                                   @RequestParam double longitude,
                                   @RequestParam(defaultValue = "en") String language) {
        return geocodingService.reverseBangladesh(latitude, longitude, language);
    }
}
