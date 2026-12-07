/**
 * INTERFACE: GeocodingService
 * PURPOSE: Defines user-triggered address search and reverse-geocoding operations.
 * OOP CONCEPTS: Abstraction keeps controllers independent from Nominatim's HTTP details.
 * INTERACTION: GeocodingController uses this contract; NominatimGeocodingService implements it.
 * WHY IT EXISTS: Provider configuration can change without changing API/controller behavior.
 * বাংলা: address search ও reverse geocoding-এর provider-independent contract।
 */
package com.emergency.management.location.service;

import com.emergency.management.location.dto.GeocodingResult;
import java.util.List;

public interface GeocodingService {
    List<GeocodingResult> searchBangladesh(String query, String language);
    GeocodingResult reverseBangladesh(double latitude, double longitude, String language);
}
