/**
 * INTERFACE: EmergencyProgressUpdateRepository
 * PURPOSE: Abstracts access to the rescue progress timeline.
 * OOP CONCEPTS: Abstraction keeps timeline persistence replaceable and hides SQL from services.
 * INTERACTION: RescueProgressService saves updates and citizen/admin readers can query them.
 * WHY IT EXISTS: Each team update must be stored as a durable, attributable event.
 * বাংলা: অগ্রগতির history database access-এর interface।
 */
package com.emergency.management.emergency.repository;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyProgressUpdate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;


public interface EmergencyProgressUpdateRepository extends JpaRepository<EmergencyProgressUpdate, Long> {
    List<EmergencyProgressUpdate> findAllByEmergencyOrderByUpdatedAtAsc(EmergencyCase emergency);
}
