/**
 * CLASS: AdministrativeAddress
 * PURPOSE: Stores the selected location names and manually supplied local detail as an emergency value object.
 * OOP CONCEPTS: Encapsulation uses private fields; composition embeds this value object inside EmergencyCase.
 * INTERACTION: Citizen request DTO creates it and EmergencyCase persists and returns it through a safe DTO.
 * WHY IT EXISTS: A structured report snapshot survives later changes to an external government location feed.
 * বাংলা: জরুরি প্রতিবেদনের সঙ্গে প্রশাসনিক ঠিকানার snapshot সংরক্ষণ করে।
 */
package com.emergency.management.emergency.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class AdministrativeAddress {
    @Column(name = "admin_division", length = 255)
    private String division;

    @Column(name = "admin_district", length = 255)
    private String district;

    @Column(name = "admin_area", length = 255)
    private String administrativeArea;

    @Column(name = "admin_sub_area", length = 255)
    private String subAdministrativeArea;

    @Column(name = "admin_ward", length = 255)
    private String ward;

    @Column(name = "locality", length = 255)
    private String locality;

    @Column(name = "landmark", length = 255)
    private String landmark;

    protected AdministrativeAddress() { }

    public AdministrativeAddress(String division, String district, String administrativeArea,
                                  String subAdministrativeArea, String ward, String locality, String landmark) {
        this.division = clean(division);
        this.district = clean(district);
        this.administrativeArea = clean(administrativeArea);
        this.subAdministrativeArea = clean(subAdministrativeArea);
        this.ward = clean(ward);
        this.locality = clean(locality);
        this.landmark = clean(landmark);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public String getDivision() { return division; }
    public String getDistrict() { return district; }
    public String getAdministrativeArea() { return administrativeArea; }
    public String getSubAdministrativeArea() { return subAdministrativeArea; }
    public String getWard() { return ward; }
    public String getLocality() { return locality; }
    public String getLandmark() { return landmark; }
}
