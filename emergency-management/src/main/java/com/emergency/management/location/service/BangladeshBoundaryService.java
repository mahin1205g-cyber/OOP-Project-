/**
 * CLASS: BangladeshBoundaryService
 * PURPOSE: Validates coordinates against the bundled Natural Earth Bangladesh multipolygon.
 * OOP CONCEPTS: Encapsulation keeps parsed polygon rings private; constructor-based dependency injection supplies
 * JsonMapper; the private ray-casting method owns the point-in-polygon rule.
 * INTERACTION: Report submission and NominatimGeocodingService call contains(latitude, longitude).
 * WHY IT EXISTS: Client-supplied coordinates must be checked against a real country boundary on the server.
 * বাংলা: সংরক্ষিত বাংলাদেশের সীমানা দিয়ে latitude ও longitude যাচাই করে।
 */
package com.emergency.management.location.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class BangladeshBoundaryService {
    private final List<CountryPolygon> polygons;

    public BangladeshBoundaryService(JsonMapper jsonMapper) {
        this.polygons = loadPolygons(jsonMapper);
    }

    public boolean contains(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)) return false;
        for (CountryPolygon polygon : polygons) {
            if (containsInRing(polygon.outerRing(), longitude, latitude)
                    && polygon.holeRings().stream().noneMatch(ring -> containsInRing(ring, longitude, latitude))) {
                return true;
            }
        }
        return false;
    }

    private List<CountryPolygon> loadPolygons(JsonMapper jsonMapper) {
        try (InputStream boundary = new ClassPathResource("boundaries/bangladesh.geojson").getInputStream()) {
            JsonNode features = jsonMapper.readTree(boundary).path("features");
            List<CountryPolygon> loaded = new ArrayList<>();
            for (JsonNode feature : features) {
                JsonNode geometry = feature.path("geometry");
                JsonNode coordinates = geometry.path("coordinates");
                if ("Polygon".equals(geometry.path("type").asText())) {
                    addPolygon(loaded, coordinates);
                } else if ("MultiPolygon".equals(geometry.path("type").asText())) {
                    coordinates.forEach(polygonCoordinates -> addPolygon(loaded, polygonCoordinates));
                }
            }
            if (loaded.isEmpty()) throw new IllegalStateException("Bangladesh boundary contains no polygons.");
            return List.copyOf(loaded);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load the Bangladesh boundary GeoJSON.", exception);
        }
    }

    private void addPolygon(List<CountryPolygon> target, JsonNode rings) {
        if (!rings.isArray() || rings.isEmpty()) return;
        List<List<Point>> parsedRings = new ArrayList<>();
        rings.forEach(parsedRing -> {
            List<Point> points = new ArrayList<>();
            parsedRing.forEach(coordinate -> {
                if (coordinate.size() >= 2) points.add(new Point(coordinate.get(0).asDouble(), coordinate.get(1).asDouble()));
            });
            if (points.size() >= 3) parsedRings.add(List.copyOf(points));
        });
        if (!parsedRings.isEmpty()) target.add(new CountryPolygon(parsedRings.getFirst(), parsedRings.stream().skip(1).toList()));
    }

    /** Uses a ray-casting crossing count with GeoJSON's longitude/latitude coordinate order. */
    private boolean containsInRing(List<Point> ring, double longitude, double latitude) {
        boolean inside = false;
        for (int current = 0, previous = ring.size() - 1; current < ring.size(); previous = current++) {
            Point a = ring.get(current);
            Point b = ring.get(previous);
            boolean crossesLatitude = (a.latitude() > latitude) != (b.latitude() > latitude);
            if (crossesLatitude) {
                double crossingLongitude = (b.longitude() - a.longitude()) * (latitude - a.latitude())
                        / (b.latitude() - a.latitude()) + a.longitude();
                if (longitude < crossingLongitude) inside = !inside;
            }
        }
        return inside;
    }

    private record Point(double longitude, double latitude) { }
    private record CountryPolygon(List<Point> outerRing, List<List<Point>> holeRings) { }
}
