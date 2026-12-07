/**
 * CLASS: CitizenEmergencySubmissionIntegrationTests
 * PURPOSE: Verifies the citizen report endpoint, persistence, ownership, idempotency, validation and access rules.
 * OOP CONCEPTS: Dependency injection composes MockMvc and repository abstractions; assertions observe the
 * encapsulated EmergencyCase lifecycle without changing its private state directly.
 * INTERACTION: Exercises CitizenEmergencyController, EmergencyReportService, EmergencyReportWriter and H2 storage.
 * WHY IT EXISTS: The report workflow needs a database-isolated regression check without writing test emergencies to Neon.
 * বাংলা: Neon-এ test report না ঢুকিয়ে H2-তে citizen report submit, save, validation ও security যাচাই করে।
 */
package com.emergency.management.emergency;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CitizenEmergencySubmissionIntegrationTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private EmergencyRepository emergencyRepository;

    private AppUser citizen;

    @BeforeEach
    void createIsolatedCitizen() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String mobileSuffix = String.format("%08d", Math.floorMod(System.nanoTime(), 100_000_000L));
        citizen = userRepository.save(new AppUser("report-" + suffix.substring(0, 12), "Test Citizen",
                "report-" + suffix + "@example.test", "017" + mobileSuffix, "test-password-hash", Role.CITIZEN));
    }

    @Test
    void validFloodReportIsSavedAndReturnedInMyReports() throws Exception {
        UUID submissionKey = UUID.randomUUID();

        mockMvc.perform(post("/api/citizen/emergencies")
                        .with(user(citizen.getUsername()).roles("CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest(submissionKey)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Test flood report"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        EmergencyCase saved = emergencyRepository.findBySubmissionKey(submissionKey).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(citizen.getId(), saved.getCitizen().getId());
        org.junit.jupiter.api.Assertions.assertNotNull(saved.getId());

        mockMvc.perform(get("/api/citizen/emergencies")
                        .with(user(citizen.getUsername()).roles("CITIZEN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(saved.getId()))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        mockMvc.perform(get("/api/admin/emergencies")
                        .with(user("admin-reviewer").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].emergency.id").value(saved.getId()))
                .andExpect(jsonPath("$[0].emergency.status").value("PENDING"));
    }

    @Test
    void repeatedSubmissionWithSameKeyReturnsTheSavedReportOnlyOnce() throws Exception {
        UUID submissionKey = UUID.randomUUID();
        String request = validRequest(submissionKey);

        mockMvc.perform(post("/api/citizen/emergencies")
                        .with(user(citizen.getUsername()).roles("CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());
        EmergencyCase saved = emergencyRepository.findBySubmissionKey(submissionKey).orElseThrow();
        mockMvc.perform(post("/api/citizen/emergencies")
                        .with(user(citizen.getUsername()).roles("CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(saved.getId()));
        org.junit.jupiter.api.Assertions.assertEquals(1,
                emergencyRepository.findAllByCitizenOrderBySubmittedAtDesc(citizen).size());
    }

    @Test
    void missingRequiredFieldsAreRejectedWithoutPersisting() throws Exception {
        String request = """
                {"title":"","description":"","category":null,"location":"","contactNumber":"",
                 "submissionKey":"%s"}
                """.formatted(UUID.randomUUID());
        mockMvc.perform(post("/api/citizen/emergencies")
                        .with(user(citizen.getUsername()).roles("CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        org.junit.jupiter.api.Assertions.assertTrue(
                emergencyRepository.findAllByCitizenOrderBySubmittedAtDesc(citizen).isEmpty());
    }

    @Test
    void incompleteCoordinatesAreRejectedWithoutPersisting() throws Exception {
        String request = validRequest(UUID.randomUUID()).replace("\"latitude\":null", "\"latitude\":23.7");

        mockMvc.perform(post("/api/citizen/emergencies")
                        .with(user(citizen.getUsername()).roles("CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INCOMPLETE_COORDINATES"));

        org.junit.jupiter.api.Assertions.assertTrue(
                emergencyRepository.findAllByCitizenOrderBySubmittedAtDesc(citizen).isEmpty());
    }

    @Test
    void reportEndpointRejectsUnauthenticatedAndNonCitizenRequests() throws Exception {
        String request = validRequest(UUID.randomUUID());

        mockMvc.perform(post("/api/citizen/emergencies").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/citizen/emergencies")
                        .with(user("rescue-test").roles("RESCUE_TEAM"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isForbidden());

        org.junit.jupiter.api.Assertions.assertTrue(
                emergencyRepository.findAllByCitizenOrderBySubmittedAtDesc(citizen).isEmpty());
    }

    private String validRequest(UUID submissionKey) {
        return """
                {
                  "title":"Test flood report",
                  "description":"Isolated integration test report; no real emergency.",
                  "category":"FLOOD",
                  "location":"Dhaka, Bangladesh",
                  "contactNumber":"01712345678",
                  "latitude":null,
                  "longitude":null,
                  "administrativeAddress":{
                    "division":"Dhaka",
                    "district":"Dhaka",
                    "administrativeArea":"Savar",
                    "subAdministrativeArea":"Ashulia",
                    "ward":"",
                    "locality":"Test locality",
                    "landmark":"Test landmark"
                  },
                  "submissionKey":"%s"
                }
                """.formatted(submissionKey);
    }
}
