/**
 * INTERFACE: UserRepository
 * PURPOSE: Defines persistence operations for stored SERMS accounts, including recovery by registered contact.
 * OOP CONCEPTS: Abstraction exposes repository methods; Spring Data supplies their implementation at runtime.
 * INTERACTION: Authentication, registration, recovery, and emergency services depend on this interface.
 * WHY IT EXISTS: Business services do not depend on SQL or a concrete repository class.
 * বাংলা: User database access ও registered contact lookup-এর abstraction interface।
 */
package com.emergency.management.user;

import java.util.Optional;
import java.util.List;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRepository extends JpaRepository<AppUser, Long> {
    List<AppUser> findAllByRole(Role role);
    List<AppUser> findAllByRoleAndEnabledTrue(Role role);
    Optional<AppUser> findByIdAndRole(Long id, Role role);
    long countByRole(Role role);
    Optional<AppUser> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
    Optional<AppUser> findByUsernameIgnoreCase(String username);
    Optional<AppUser> findByEmailIgnoreCase(String email);
    List<AppUser> findAllByMobileNumberIn(Collection<String> mobileNumbers);
    Optional<AppUser> findByFullNameIgnoreCaseAndEmailIgnoreCase(String fullName, String email);
    Optional<AppUser> findByFullNameIgnoreCaseAndMobileNumber(String fullName, String mobileNumber);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByMobileNumber(String mobileNumber);
}
