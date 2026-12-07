/**
 * INTERFACE: AdministrativePointResolver
 * PURPOSE: Defines reverse lookup of a coordinate into official administrative names.
 * OOP CONCEPTS: Abstraction hides the GIS provider and lets the application depend on a small contract.
 * INTERACTION: DatabaseAdministrativeLocationService delegates point resolution to DghsAdministrativeLocationService.
 * WHY IT EXISTS: Dropdown data can come from Neon while map point lookup remains a separate capability.
 * বাংলা: মানচিত্রের স্থানাঙ্ক থেকে সরকারি এলাকার নাম খোঁজার interface।
 */
package com.emergency.management.location.service;

import com.emergency.management.location.dto.AdministrativeAddressDetails;

public interface AdministrativePointResolver {
    AdministrativeAddressDetails resolvePoint(double latitude, double longitude);
}
