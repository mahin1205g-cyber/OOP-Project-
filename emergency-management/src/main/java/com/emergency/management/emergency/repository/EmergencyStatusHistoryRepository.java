/**
 * INTERFACE: EmergencyStatusHistoryRepository
 * PURPOSE: Abstracts chronological persistence reads for emergency lifecycle events.
 * OOP CONCEPTS: Interface abstraction lets services use a repository contract implemented by Spring Data.
 * INTERACTION: AdminEmergencyService and EmergencyReportService load events for authorized views.
 * WHY IT EXISTS: Tracking screens must use stored lifecycle timestamps and actors.
 * বাংলা: emergency status history সংরক্ষণ ও সময়ক্রমে পড়ার repository।
 */
package com.emergency.management.emergency.repository;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyStatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmergencyStatusHistoryRepository extends JpaRepository<EmergencyStatusHistory, Long> {
    List<EmergencyStatusHistory> findAllByEmergencyOrderByChangedAtAsc(EmergencyCase emergency);
}
