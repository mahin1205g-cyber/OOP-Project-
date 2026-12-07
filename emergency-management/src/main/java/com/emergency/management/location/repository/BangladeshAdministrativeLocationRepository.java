/**
 * REPOSITORY: BangladeshAdministrativeLocationRepository
 * PURPOSE: Provides distinct, parent-filtered administrative names from the persisted official location records.
 * OOP CONCEPTS: Interface abstraction separates lookup policy from JPA query implementation.
 * INTERACTION: DatabaseAdministrativeLocationService calls these queries; Spring Data JPA implements them.
 * WHY IT EXISTS: Each dropdown level needs a safe query scoped to its selected parent.
 * বাংলা: নির্বাচিত parent অনুযায়ী database থেকে আলাদা location option আনে।
 */
package com.emergency.management.location.repository;

import com.emergency.management.location.domain.BangladeshAdministrativeLocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BangladeshAdministrativeLocationRepository
        extends JpaRepository<BangladeshAdministrativeLocation, Long> {

    @Query("select distinct location.divisionName from BangladeshAdministrativeLocation location "
            + "order by location.divisionName")
    List<String> findDivisionNames();

    @Query("select distinct location.districtName from BangladeshAdministrativeLocation location "
            + "where location.divisionName = :division order by location.districtName")
    List<String> findDistrictNames(@Param("division") String division);

    @Query("select distinct location.upazilaName from BangladeshAdministrativeLocation location "
            + "where location.divisionName = :division and location.districtName = :district "
            + "order by location.upazilaName")
    List<String> findUpazilaNames(@Param("division") String division, @Param("district") String district);

    @Query("select distinct location.unionName from BangladeshAdministrativeLocation location "
            + "where location.divisionName = :division and location.districtName = :district "
            + "and location.upazilaName = :upazila order by location.unionName")
    List<String> findUnionNames(@Param("division") String division, @Param("district") String district,
                                @Param("upazila") String upazila);

    @Query("select distinct location.wardName from BangladeshAdministrativeLocation location "
            + "where location.divisionName = :division and location.districtName = :district "
            + "order by location.wardName")
    List<String> findWardNamesByDistrict(@Param("division") String division, @Param("district") String district);

    @Query("select distinct location.wardName from BangladeshAdministrativeLocation location "
            + "where location.divisionName = :division and location.districtName = :district "
            + "and location.upazilaName = :upazila order by location.wardName")
    List<String> findWardNamesByUpazila(@Param("division") String division, @Param("district") String district,
                                        @Param("upazila") String upazila);

    @Query("select distinct location.wardName from BangladeshAdministrativeLocation location "
            + "where location.divisionName = :division and location.districtName = :district "
            + "and location.upazilaName = :upazila and location.unionName = :selectedUnion "
            + "order by location.wardName")
    List<String> findWardNamesByUnion(@Param("division") String division, @Param("district") String district,
                                     @Param("upazila") String upazila,
                                     @Param("selectedUnion") String selectedUnion);
}
