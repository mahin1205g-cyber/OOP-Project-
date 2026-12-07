/**
 * CLASS: DghsAdministrativeLocationService
 * PURPOSE: Resolves a map/GPS point to the official administrative polygon containing it.
 * OOP CONCEPTS: Implements AdministrativePointResolver (method overriding and runtime polymorphism); private client
 * state is encapsulated and constructor-based dependency injection supplies RestClient and BangladeshBoundaryService.
 * INTERACTION: DatabaseAdministrativeLocationService delegates coordinate resolution here; dropdown names come from Neon.
 * WHY IT EXISTS: The source layer has ward geometry for point-in-polygon lookup while Neon stores stable dropdown names.
 * বাংলা: DGHS-এর polygon ব্যবহার করে map/GPS point-এর প্রশাসনিক ঠিকানা বের করে।
 */
package com.emergency.management.location.service;

import com.emergency.management.location.dto.AdministrativeAddressDetails;
import com.emergency.management.shared.exception.BusinessRuleException;
import tools.jackson.databind.JsonNode;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class DghsAdministrativeLocationService implements AdministrativePointResolver {
    private static final String OUT_FIELDS = "division,district,upazila,union_,ward_name";

    private final RestClient restClient;
    private final String layerUrl;
    private final BangladeshBoundaryService boundaryService;

    public DghsAdministrativeLocationService(RestClient.Builder builder,
                                             BangladeshBoundaryService boundaryService,
                                             @Value("${serms.locations.dghs-layer-url}") String layerUrl) {
        this.restClient = builder.build();
        this.boundaryService = boundaryService;
        this.layerUrl = layerUrl.replaceAll("/$", "");
    }

    /** Finds the official administrative row containing a selected GPS/map point, without returning geometry. */
    @Override
    public AdministrativeAddressDetails resolvePoint(double latitude, double longitude) {
        if (!boundaryService.contains(latitude, longitude)) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "LOCATION_OUTSIDE_BANGLADESH",
                    "Select a point inside Bangladesh.");
        }
        String geometry = "{\"x\":" + longitude + ",\"y\":" + latitude
                + ",\"spatialReference\":{\"wkid\":4326}}";
        JsonNode response = request(UriComponentsBuilder.fromUriString(layerUrl + "/query")
                .queryParam("where", "1=1")
                .queryParam("geometry", geometry)
                .queryParam("geometryType", "esriGeometryPoint")
                .queryParam("inSR", 4326)
                .queryParam("spatialRel", "esriSpatialRelIntersects")
                .queryParam("outFields", OUT_FIELDS)
                .queryParam("returnGeometry", false)
                .queryParam("resultRecordCount", 1)
                .queryParam("f", "json")
                .build().encode().toUri());
        JsonNode features = response.path("features");
        if (!features.isArray() || features.isEmpty()) return null;
        JsonNode attributes = features.get(0).path("attributes");
        return new AdministrativeAddressDetails(text(attributes, "division"), text(attributes, "district"),
                text(attributes, "upazila"), text(attributes, "union_"), text(attributes, "ward_name"), null, null);
    }

    private JsonNode request(URI uri) {
        try {
            JsonNode response = restClient.get().uri(uri).retrieve().body(JsonNode.class);
            if (response == null || response.has("error")) throw providerUnavailable();
            return response;
        } catch (BusinessRuleException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw providerUnavailable();
        }
    }

    private String text(JsonNode attributes, String field) {
        String value = attributes.path(field).asText("").trim();
        return value.isBlank() ? null : value;
    }

    private BusinessRuleException providerUnavailable() {
        return new BusinessRuleException(HttpStatus.SERVICE_UNAVAILABLE, "OFFICIAL_LOCATION_DATA_UNAVAILABLE",
                "Official Bangladesh administrative location data is temporarily unavailable.");
    }
}
