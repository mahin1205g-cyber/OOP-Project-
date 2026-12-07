/**
 * ENTITY: BangladeshAdministrativeLocation
 * PURPOSE: Stores one official Bangladesh ward and its division-to-union parent names in PostgreSQL.
 * OOP CONCEPTS: Encapsulation keeps persisted fields private; a protected constructor is reserved for JPA hydration.
 * INTERACTION: BangladeshAdministrativeLocationRepository reads these rows for DatabaseAdministrativeLocationService.
 * WHY IT EXISTS: Cascading form options must remain available from Neon without depending on a live GIS request.
 * বাংলা: সরকারি ward ও তার ঊর্ধ্বতন এলাকার নাম Neon database-এ সংরক্ষণ করে।
 */
package com.emergency.management.location.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bangladesh_administrative_locations")
public class BangladeshAdministrativeLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "division_name", nullable = false, length = 255)
    private String divisionName;

    @Column(name = "district_name", nullable = false, length = 255)
    private String districtName;

    @Column(name = "upazila_name", nullable = false, length = 255)
    private String upazilaName;

    @Column(name = "union_name", nullable = false, length = 255)
    private String unionName;

    @Column(name = "ward_name", nullable = false, length = 255)
    private String wardName;

    @Column(name = "union_code", nullable = false, length = 50)
    private String unionCode;

    @Column(name = "ward_code", nullable = false, length = 50)
    private String wardCode;

    @Column(name = "data_source", nullable = false, length = 100, insertable = false, updatable = false)
    private String dataSource;

    @Column(name = "imported_at", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime importedAt;

    protected BangladeshAdministrativeLocation() {
    }
}
