/**
 * RECORD: AdministrativeAddressDetails
 * PURPOSE: Transfers the selected administrative names and user-entered locality details.
 * OOP CONCEPTS: Immutable record encapsulation keeps the API value separate from JPA entities.
 * INTERACTION: Location services return it, the citizen report request accepts it, and EmergencyCase stores its values.
 * WHY IT EXISTS: A report needs a structured address snapshot without copying the government dataset into Neon.
 * বাংলা: সরকারি এলাকার নাম ও নাগরিকের লেখা ঠিকানার তথ্য নিরাপদ immutable DTO-তে রাখে।
 */
package com.emergency.management.location.dto;

import com.emergency.management.emergency.domain.AdministrativeAddress;
import jakarta.validation.constraints.Size;

public record AdministrativeAddressDetails(
        @Size(max = 255) String division,
        @Size(max = 255) String district,
        @Size(max = 255) String administrativeArea,
        @Size(max = 255) String subAdministrativeArea,
        @Size(max = 255) String ward,
        @Size(max = 255) String locality,
        @Size(max = 255) String landmark) {

    public AdministrativeAddress toDomain() {
        if (blank(division) && blank(district) && blank(administrativeArea)
                && blank(subAdministrativeArea) && blank(ward) && blank(locality) && blank(landmark)) {
            return null;
        }
        return new AdministrativeAddress(division, district, administrativeArea,
                subAdministrativeArea, ward, locality, landmark);
    }

    public static AdministrativeAddressDetails from(AdministrativeAddress address) {
        if (address == null) return null;
        return new AdministrativeAddressDetails(address.getDivision(), address.getDistrict(),
                address.getAdministrativeArea(), address.getSubAdministrativeArea(), address.getWard(),
                address.getLocality(), address.getLandmark());
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
