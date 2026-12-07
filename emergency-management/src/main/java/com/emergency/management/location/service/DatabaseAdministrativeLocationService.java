/**
 * SERVICE: DatabaseAdministrativeLocationService
 * PURPOSE: Serves cascading division, district, upazila, union, and ward options from Neon-backed JPA records.
 * OOP CONCEPTS: Implements AdministrativeLocationService (overriding and runtime polymorphism); private dependencies
 * are encapsulated and constructor-based dependency injection supplies the repository and independent point resolver.
 * INTERACTION: AdministrativeLocationController delegates dropdown requests here; NominatimGeocodingService uses the
 * same service contract for point resolution, delegated to DghsAdministrativeLocationService.
 * WHY IT EXISTS: A live GIS outage must not empty the address dropdowns after the official data is imported.
 * বাংলা: dropdown Neon database থেকে চালায়; map-এর point lookup আলাদা official resolver-এ পাঠায়।
 */
package com.emergency.management.location.service;

import com.emergency.management.location.dto.AdministrativeAddressDetails;
import com.emergency.management.location.dto.AdministrativeLocationLevel;
import com.emergency.management.location.repository.BangladeshAdministrativeLocationRepository;
import com.emergency.management.shared.exception.BusinessRuleException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class DatabaseAdministrativeLocationService implements AdministrativeLocationService {
    private final BangladeshAdministrativeLocationRepository locationRepository;
    private final AdministrativePointResolver pointResolver;

    public DatabaseAdministrativeLocationService(BangladeshAdministrativeLocationRepository locationRepository,
                                                 AdministrativePointResolver pointResolver) {
        this.locationRepository = locationRepository;
        this.pointResolver = pointResolver;
    }

    @Override
    public List<String> findOptions(AdministrativeLocationLevel level, String division,
                                    String district, String administrativeArea, String union) {
        return switch (level) {
            case DIVISION -> locationRepository.findDivisionNames();
            case DISTRICT -> locationRepository.findDistrictNames(required(division, "division"));
            case UPAZILA -> locationRepository.findUpazilaNames(
                    required(division, "division"), required(district, "district"));
            case UNION -> locationRepository.findUnionNames(required(division, "division"),
                    required(district, "district"), required(administrativeArea, "upazila"));
            case WARD -> findWardNames(division, district, administrativeArea, union);
        };
    }

    @Override
    public AdministrativeAddressDetails resolvePoint(double latitude, double longitude) {
        return pointResolver.resolvePoint(latitude, longitude);
    }

    private List<String> findWardNames(String division, String district, String upazila, String union) {
        String selectedDivision = required(division, "division");
        String selectedDistrict = required(district, "district");
        if (union != null && !union.isBlank()) {
            return locationRepository.findWardNamesByUnion(selectedDivision, selectedDistrict,
                    required(upazila, "upazila"), union.trim());
        }
        if (upazila != null && !upazila.isBlank()) {
            return locationRepository.findWardNamesByUpazila(selectedDivision, selectedDistrict, upazila.trim());
        }
        return locationRepository.findWardNamesByDistrict(selectedDivision, selectedDistrict);
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 255) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "LOCATION_PARENT_REQUIRED",
                    "Select a valid parent location before requesting child locations.");
        }
        return value.trim();
    }
}
