/**
 * RECORD: GeocodingResult
 * PURPOSE: Carries a provider-derived label, exact coordinates, and whether an official fallback supplied the label.
 * OOP CONCEPTS: Immutable record components encapsulate the public result without exposing provider JSON.
 * INTERACTION: NominatimGeocodingService maps Nominatim or official-area fallback results for GeocodingController.
 * WHY IT EXISTS: The frontend can show a precise point even when street-level reverse geocoding is unavailable.
 * বাংলা: address উৎসসহ নির্ভুল স্থানাঙ্কের নিরাপদ response।
 */
package com.emergency.management.location.dto;

public record GeocodingResult(String displayName, double latitude, double longitude, boolean fallback) { }
