/**
 * CLASS: NominatimGeocodingService
 * PURPOSE: Calls the configurable Nominatim provider for user-requested Bangladesh search and reverse lookup.
 * OOP CONCEPTS: Implements GeocodingService (abstraction and runtime polymorphism); private cache/rate state is
 * encapsulated; constructor-based dependency injection supplies RestClient, boundary validation, and the official-area fallback.
 * INTERACTION: GeocodingController delegates requests here; EmergencyReportService independently validates coordinates.
 * WHY IT EXISTS: User-triggered Nominatim lookups stay throttled while selected points remain usable during lookup gaps.
 * বাংলা: Nominatim না পেলে সরকারি এলাকার নাম বা আসল স্থানাঙ্ক দিয়ে map point ব্যবহারযোগ্য রাখে।
 */
package com.emergency.management.location.service;

import com.emergency.management.location.dto.GeocodingResult;
import com.emergency.management.location.dto.AdministrativeAddressDetails;
import com.emergency.management.shared.exception.BusinessRuleException;
import tools.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class NominatimGeocodingService implements GeocodingService {
    private static final long CACHE_SECONDS = 600;
    private static final long MINIMUM_REQUEST_INTERVAL_MILLIS = 1_100;
    private final RestClient restClient;
    private final BangladeshBoundaryService boundaryService;
    private final AdministrativeLocationService administrativeLocationService;
    private final String nominatimBaseUrl;
    private final String frontendOrigin;
    private final String userAgent;
    private final ConcurrentHashMap<String, CachedResult> cache = new ConcurrentHashMap<>();
    private long nextAllowedRequestAt;

    public NominatimGeocodingService(RestClient.Builder builder,
                                     BangladeshBoundaryService boundaryService,
                                     AdministrativeLocationService administrativeLocationService,
                                     @Value("${serms.nominatim.base-url}") String baseUrl,
                                     @Value("${serms.frontend-origin}") String frontendOrigin,
                                     @Value("${serms.nominatim.user-agent}") String userAgent) {
        this.restClient = builder.build();
        this.boundaryService = boundaryService;
        this.administrativeLocationService = administrativeLocationService;
        this.nominatimBaseUrl = baseUrl.replaceAll("/$", "");
        this.frontendOrigin = frontendOrigin;
        this.userAgent = userAgent;
    }

    @Override
    public List<GeocodingResult> searchBangladesh(String query, String language) {
        String cleaned = query == null ? "" : query.trim();
        if (cleaned.length() < 3) return List.of();
        String locale = normalizeLanguage(language);
        String key = "search:" + locale + ":" + cleaned.toLowerCase(Locale.ROOT);
        JsonNode results = fetchCached(key, locale, UriComponentsBuilder.fromUriString(nominatimBaseUrl).path("/search")
                .queryParam("q", cleaned)
                .queryParam("format", "jsonv2")
                .queryParam("countrycodes", "bd")
                .queryParam("addressdetails", 1)
                .queryParam("limit", 5)
                .queryParam("accept-language", locale)
                .build().encode().toUri());
        List<GeocodingResult> matches = new ArrayList<>();
        results.forEach(result -> {
            if ("bd".equalsIgnoreCase(result.path("address").path("country_code").asText())) {
                GeocodingResult mapped = mapResult(result);
                if (boundaryService.contains(mapped.latitude(), mapped.longitude())) matches.add(mapped);
            }
        });
        return List.copyOf(matches);
    }

    @Override
    public GeocodingResult reverseBangladesh(double latitude, double longitude, String language) {
        if (!boundaryService.contains(latitude, longitude)) throw outsideBangladesh();
        String locale = normalizeLanguage(language);
        String key = "reverse:" + locale + ":" + String.format(Locale.ROOT, "%.5f,%.5f", latitude, longitude);
        try {
            JsonNode result = fetchCached(key, locale, UriComponentsBuilder.fromUriString(nominatimBaseUrl).path("/reverse")
                    .queryParam("lat", latitude)
                    .queryParam("lon", longitude)
                    .queryParam("format", "jsonv2")
                    .queryParam("addressdetails", 1)
                    .queryParam("zoom", 18)
                    .queryParam("accept-language", locale)
                    .build().encode().toUri());
            if ("bd".equalsIgnoreCase(result.path("address").path("country_code").asText())) {
                return mapResult(result);
            }
        } catch (BusinessRuleException exception) {
            if ("LOCATION_OUTSIDE_BANGLADESH".equals(exception.getCode())) throw exception;
        } catch (RuntimeException exception) {
            // A malformed or empty provider response uses the same truthful location fallback.
        }
        // Nominatim can lack a street-level object or be temporarily unavailable; use the official area row,
        // then the exact selected coordinates, so a valid map/GPS point remains usable without inventing an address.
        return fallbackResult(latitude, longitude, locale);
    }

    private JsonNode fetchCached(String key, String locale, java.net.URI uri) {
        CachedResult cached = cache.get(key);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) return cached.result();
        try {
            JsonNode fetched = requestNominatim(uri, locale);
            cache.put(key, new CachedResult(fetched, Instant.now().plusSeconds(CACHE_SECONDS)));
            return fetched;
        } catch (BusinessRuleException exception) {
            throw exception;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 429) {
                throw new BusinessRuleException(HttpStatus.TOO_MANY_REQUESTS, "GEOCODING_RATE_LIMITED",
                        "Location search is temporarily rate-limited. Please wait before trying again.");
            }
            throw new BusinessRuleException(HttpStatus.SERVICE_UNAVAILABLE, "GEOCODING_UNAVAILABLE",
                    "The map address service is temporarily unavailable.");
        } catch (RuntimeException exception) {
            throw new BusinessRuleException(HttpStatus.SERVICE_UNAVAILABLE, "GEOCODING_UNAVAILABLE",
                    "The map address service is temporarily unavailable.");
        }
    }

    /** Serializes provider traffic across all application requests to stay below the public service limit. */
    // Serialize public-provider calls and identify SERMS so explicit map searches follow Nominatim's usage policy.
    private synchronized JsonNode requestNominatim(java.net.URI uri, String locale) {
        long now = System.currentTimeMillis();
        if (now < nextAllowedRequestAt) {
            throw new BusinessRuleException(HttpStatus.TOO_MANY_REQUESTS, "GEOCODING_RATE_LIMITED",
                    "Please wait a moment before making another map search.");
        }
        nextAllowedRequestAt = now + MINIMUM_REQUEST_INTERVAL_MILLIS;
        return restClient.get().uri(uri)
                .header("Accept-Language", locale)
                .header("Referer", frontendOrigin)
                .header("User-Agent", userAgent)
                .retrieve().body(JsonNode.class);
    }

    private GeocodingResult mapResult(JsonNode node) {
        try {
            String displayName = node.path("display_name").asText("").trim();
            if (displayName.isBlank()) throw new IllegalArgumentException("The geocoder returned no address label.");
            return new GeocodingResult(displayName,
                    Double.parseDouble(node.path("lat").asText()),
                    Double.parseDouble(node.path("lon").asText()), false);
        } catch (RuntimeException exception) {
            throw new BusinessRuleException(HttpStatus.SERVICE_UNAVAILABLE, "GEOCODING_INVALID_RESPONSE",
                    "The map address service returned an invalid result.");
        }
    }

    private GeocodingResult fallbackResult(double latitude, double longitude, String language) {
        try {
            AdministrativeAddressDetails address = administrativeLocationService.resolvePoint(latitude, longitude);
            if (address != null) {
                String areaName = Stream.of(address.division(), address.district(), address.administrativeArea(),
                                address.subAdministrativeArea(), address.ward())
                        .filter(value -> value != null && !value.isBlank())
                        .distinct()
                        .reduce((left, right) -> left + ", " + right)
                        .orElse("");
                if (!areaName.isBlank()) return new GeocodingResult(areaName, latitude, longitude, true);
            }
        } catch (RuntimeException ignored) {
            // Coordinates have already passed the Bangladesh boundary check and remain a truthful location fallback.
        }
        String coordinates = String.format(Locale.ROOT, "%.5f, %.5f", latitude, longitude);
        String label = "bn".equals(language) ? "স্থানাঙ্ক: " + coordinates : "Coordinates: " + coordinates;
        return new GeocodingResult(label, latitude, longitude, true);
    }

    private String normalizeLanguage(String language) {
        return "bn".equalsIgnoreCase(language) ? "bn" : "en";
    }

    private BusinessRuleException outsideBangladesh() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "LOCATION_OUTSIDE_BANGLADESH",
                "Select a location inside Bangladesh.");
    }

    private record CachedResult(JsonNode result, Instant expiresAt) { }
}
