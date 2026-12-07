/**
 * INTERFACE: AdministrativeLocationService
 * PURPOSE: Defines cascading dropdown and coordinate-resolution operations for Bangladesh administrative areas.
 * OOP CONCEPTS: Abstraction hides storage and GIS provider details behind an application contract.
 * INTERACTION: AdministrativeLocationController uses this interface; DatabaseAdministrativeLocationService
 * implements it and delegates point lookup through AdministrativePointResolver.
 * WHY IT EXISTS: The form can use persisted names while coordinate lookup remains replaceable.
 * বাংলা: location dropdown ও coordinate lookup-এর provider-independent contract।
 */
package com.emergency.management.location.service;

import com.emergency.management.location.dto.AdministrativeAddressDetails;
import com.emergency.management.location.dto.AdministrativeLocationLevel;
import java.util.List;

public interface AdministrativeLocationService {
    List<String> findOptions(AdministrativeLocationLevel level, String division,
                             String district, String administrativeArea, String union);

    AdministrativeAddressDetails resolvePoint(double latitude, double longitude);
}
