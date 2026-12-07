/**
 * INTERFACE: RecoveryTokenRepository
 * PURPOSE: Defines hashed token lookup and persistence for recovery workflows.
 * OOP CONCEPTS: Abstraction keeps token management independent of the JPA implementation.
 * INTERACTION: RecoveryService depends on this contract for issue and one-time verification.
 * WHY IT EXISTS: A raw token is never stored in the database.
 * বাংলা: hash করা recovery token খোঁজা ও সংরক্ষণের abstraction।
 */
package com.emergency.management.auth.repository;

import com.emergency.management.auth.domain.RecoveryPurpose;
import com.emergency.management.auth.domain.RecoveryToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;


public interface RecoveryTokenRepository extends JpaRepository<RecoveryToken, Long> {
    Optional<RecoveryToken> findByTokenHashAndPurpose(String tokenHash, RecoveryPurpose purpose);
}
