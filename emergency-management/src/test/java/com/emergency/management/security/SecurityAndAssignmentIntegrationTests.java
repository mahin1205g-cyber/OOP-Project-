/**
 * CLASS: SecurityAndAssignmentIntegrationTests
 * PURPOSE: Tests stored-role login, citizen registration, and admin-only rescue-team assignment policies.
 * OOP CONCEPTS: Tests rely on injected abstractions and constructor-created domain objects to verify
 * encapsulated lifecycle rules, service composition, and role polymorphism.
 * INTERACTION: MockMvc crosses the real Spring Security/controller/service/repository stack using H2.
 * WHY IT EXISTS: Authorization and assignment audit requirements need executable proof without Neon data.
 * বাংলা: H2 database-এ login, citizen registration ও admin assignment-এর security পরীক্ষা।
 */
package com.emergency.management.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.emergency.management.assignment.domain.AssignmentHistory;
import com.emergency.management.assignment.repository.AssignmentHistoryRepository;
import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyCategory;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.repository.EmergencyProgressUpdateRepository;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.emergency.repository.EmergencyStatusHistoryRepository;
import com.emergency.management.notification.repository.NotificationRepository;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;


@SpringBootTest
@AutoConfigureMockMvc
class SecurityAndAssignmentIntegrationTests {
    private static final String PASSWORD = "P@ssword2026";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private RescueTeamRepository rescueTeamRepository;
    @Autowired private RescueTeamMemberRepository rescueTeamMemberRepository;
    @Autowired private EmergencyRepository emergencyRepository;
    @Autowired private AssignmentHistoryRepository assignmentHistoryRepository;
    @Autowired private EmergencyProgressUpdateRepository progressUpdateRepository;
    @Autowired private EmergencyStatusHistoryRepository statusHistoryRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private AppUser admin;
    private AppUser citizen;
    private AppUser teamAccount;
    private RescueTeam eligibleTeam;
    private RescueTeam alternateTeam;
    private RescueTeam ineligibleTeam;
    private EmergencyCase approvedEmergency;
    private EmergencyCase submittedEmergency;
    private EmergencyCase assignedEmergency;
    private int mobileSerial;

    @BeforeEach
    void seedIsolatedRows() {
        notificationRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        assignmentHistoryRepository.deleteAll();
        progressUpdateRepository.deleteAll();
        emergencyRepository.deleteAll();
        rescueTeamMemberRepository.deleteAll();
        rescueTeamRepository.deleteAll();
        userRepository.deleteAll();
        mobileSerial = 1;

        admin = userRepository.save(user("admin", Role.ADMIN));
        citizen = userRepository.save(user("citizen", Role.CITIZEN));
        teamAccount = userRepository.save(user("rescue-one", Role.RESCUE_TEAM));
        AppUser alternateAccount = userRepository.save(user("rescue-two", Role.RESCUE_TEAM));
        AppUser inactiveTeamAccount = userRepository.save(user("rescue-three", Role.RESCUE_TEAM));

        eligibleTeam = createActiveTeam("Dhaka Rescue Unit", "Dhaka", teamAccount);
        alternateTeam = createActiveTeam("Khulna Rescue Unit", "Khulna", alternateAccount);
        ineligibleTeam = new RescueTeam("Inactive Rescue Unit", "Rajshahi", inactiveTeamAccount);
        ineligibleTeam = rescueTeamRepository.save(ineligibleTeam);

        approvedEmergency = new EmergencyCase("Approved flood", "Water entered homes.",
                EmergencyCategory.FLOOD, "Dhaka", 23.6850, 90.3563, citizen);
        approvedEmergency.approve();
        approvedEmergency = emergencyRepository.save(approvedEmergency);

        submittedEmergency = emergencyRepository.save(new EmergencyCase("New fire", "Smoke in a shop.",
                EmergencyCategory.FIRE, "Khulna", 23.6850, 90.3563, citizen));

        assignedEmergency = new EmergencyCase("Assigned cyclone", "Roof damage.",
                EmergencyCategory.CYCLONE, "Barishal", 23.6850, 90.3563, citizen);
        assignedEmergency.approve();
        assignedEmergency.assign(ineligibleTeam);
        assignedEmergency = emergencyRepository.save(assignedEmergency);
    }

    @Test
    void loginAcceptsTheStoredCitizenRescueAndAdminRoles() throws Exception {
        for (Role role : EnumSet.allOf(Role.class)) {
            AppUser account = switch (role) {
                case ADMIN -> admin;
                case CITIZEN -> citizen;
                case RESCUE_TEAM -> teamAccount;
            };
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"usernameOrEmail":"%s","password":"%s","selectedRole":"%s"}
                                    """.formatted(account.getUsername(), PASSWORD, role)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.user.role").value(role.name()));
        }
    }

    @Test
    void loginDoesNotTrustASelectedRoleThatDiffersFromStoredRole() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"admin","password":"%s","selectedRole":"CITIZEN"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void loginRejectsAnIncorrectPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"citizen","password":"Wrong!Password2026","selectedRole":"CITIZEN"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void publicRegistrationAlwaysCreatesCitizenAndStoresBcryptHash() throws Exception {
        mockMvc.perform(post("/api/auth/register/citizen").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"New Citizen","username":"new-citizen","email":"new@example.com",
                                 "mobileNumber":"01712345678","password":"Strong!Pass2026",
                                 "confirmPassword":"Strong!Pass2026","role":"ADMIN"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("CITIZEN"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());

        AppUser created = userRepository.findByUsernameIgnoreCase("new-citizen").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(Role.CITIZEN, created.getRole());
        org.junit.jupiter.api.Assertions.assertNotEquals("Strong!Pass2026", created.getPassword());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches("Strong!Pass2026", created.getPassword()));
    }

    @Test
    void duplicateUsernameAndEmailAreRejected() throws Exception {
        String duplicateUsername = """
                {"fullName":"Duplicate","username":"citizen","email":"fresh@example.com",
                 "mobileNumber":"01812345678","password":"Strong!Pass2026","confirmPassword":"Strong!Pass2026"}
                """;
        mockMvc.perform(post("/api/auth/register/citizen").contentType(MediaType.APPLICATION_JSON).content(duplicateUsername))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("USERNAME_TAKEN"));

        String duplicateEmail = """
                {"fullName":"Duplicate","username":"fresh-user","email":"citizen@example.com",
                 "mobileNumber":"01812345678","password":"Strong!Pass2026","confirmPassword":"Strong!Pass2026"}
                """;
        mockMvc.perform(post("/api/auth/register/citizen").contentType(MediaType.APPLICATION_JSON).content(duplicateEmail))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("EMAIL_TAKEN"));
    }

    @Test
    void weakPasswordAndConfirmationMismatchAreRejected() throws Exception {
        String weakPassword = """
                {"fullName":"New Citizen","username":"newcitizen","email":"new@example.com",
                 "mobileNumber":"01712345678","password":"password","confirmPassword":"password"}
                """;
        mockMvc.perform(post("/api/auth/register/citizen").contentType(MediaType.APPLICATION_JSON).content(weakPassword))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        String mismatch = """
                {"fullName":"New Citizen","username":"newcitizen","email":"new@example.com",
                 "mobileNumber":"01712345678","password":"Strong!Pass2026","confirmPassword":"Other!Pass2026"}
                """;
        mockMvc.perform(post("/api/auth/register/citizen").contentType(MediaType.APPLICATION_JSON).content(mismatch))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanAssignAndAuditAuthenticatedActorAndTimestamp() throws Exception {
        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", approvedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + eligibleTeam.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.assignedTeamName").value("Dhaka Rescue Unit"));

        List<AssignmentHistory> savedHistory = assignmentHistoryRepository.findAll();
        org.junit.jupiter.api.Assertions.assertEquals(1, savedHistory.size());
        org.junit.jupiter.api.Assertions.assertEquals(admin.getId(), savedHistory.getFirst().getPerformedBy().getId());
        org.junit.jupiter.api.Assertions.assertNotNull(savedHistory.getFirst().getPerformedAt());

        mockMvc.perform(get("/api/admin/emergencies/{id}/assignment-history", approvedEmergency.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].adminUsername").value("admin"))
                .andExpect(jsonPath("$[0].performedAt").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "citizen", roles = "CITIZEN")
    void citizenCannotAssignARescueTeamAndReceivesForbidden() throws Exception {
        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", approvedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + eligibleTeam.getId() + "}"))
                .andExpect(status().isForbidden());
        org.junit.jupiter.api.Assertions.assertTrue(assignmentHistoryRepository.findAll().isEmpty());
    }

    @Test
    @WithMockUser(username = "rescue-three", roles = "RESCUE_TEAM")
    void rescueTeamCannotAssignARescueTeamAndReceivesForbidden() throws Exception {
        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", approvedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + eligibleTeam.getId() + "}"))
                .andExpect(status().isForbidden());
        org.junit.jupiter.api.Assertions.assertTrue(assignmentHistoryRepository.findAll().isEmpty());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCannotAssignUnknownOrIneligibleTeamsOrUnapprovedEmergencies() throws Exception {
        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", approvedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"teamId\":999999}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESCUE_TEAM_NOT_FOUND"));

        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", approvedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + ineligibleTeam.getId() + "}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("RESCUE_TEAM_INELIGIBLE"));

        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", submittedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + eligibleTeam.getId() + "}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("EMERGENCY_NOT_APPROVED"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanReassignAndCancelWithAnAuditRowForEachChange() throws Exception {
        mockMvc.perform(put("/api/admin/emergencies/{id}/assignment", assignedEmergency.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + alternateTeam.getId() + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.assignedTeamName").value("Khulna Rescue Unit"));
        mockMvc.perform(delete("/api/admin/emergencies/{id}/assignment", assignedEmergency.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/admin/emergencies/{id}/assignment-history", assignedEmergency.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].adminUsername").value("admin"))
                .andExpect(jsonPath("$[1].adminUsername").value("admin"))
                .andExpect(jsonPath("$[0].performedAt").isNotEmpty())
                .andExpect(jsonPath("$[1].performedAt").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "rescue-three", roles = "RESCUE_TEAM")
    void rescueTeamCanSeeOnlyItsAssignedEmergencies() throws Exception {
        mockMvc.perform(get("/api/rescue-team/emergencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(assignedEmergency.getId()))
                .andExpect(jsonPath("$[0].title").value("Assigned cyclone"));
    }

    @Test
    void assignedTeamCanResolveEmergencyAndCitizenCanTrackTheUpdate() throws Exception {
        Long emergencyId = approvedEmergency.getId();

        mockMvc.perform(post("/api/admin/emergencies/{id}/assignment", emergencyId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{" + "\"teamId\":" + eligibleTeam.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        mockMvc.perform(get("/api/rescue-team/emergencies")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("rescue-one").roles("RESCUE_TEAM")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(emergencyId));

        mockMvc.perform(post("/api/rescue-team/emergencies/{id}/accept", emergencyId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("rescue-one").roles("RESCUE_TEAM")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(patch("/api/rescue-team/emergencies/{id}/progress", emergencyId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("rescue-one").roles("RESCUE_TEAM"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"note\":\"Rescue operation started.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/rescue-team/emergencies/{id}/progress", emergencyId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("rescue-one").roles("RESCUE_TEAM"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"note\":\"Residents are safe.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(get("/api/citizen/emergencies/{id}/tracking", emergencyId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("citizen").roles("CITIZEN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emergency.status").value("RESOLVED"))
                .andExpect(jsonPath("$.progressUpdates.length()").value(2));
    }

    @Test
    void recoveryMatchesRegisteredDetailsWithoutSendingMessages() throws Exception {
        String replacementPassword = "NewP@ssword2026";
        mockMvc.perform(post("/api/auth/recover/password").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"registeredEmailOrMobile":"citizen@example.com",
                                 "newPassword":"%s","confirmPassword":"%s"}
                                """.formatted(replacementPassword, replacementPassword)))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(replacementPassword,
                userRepository.findByUsernameIgnoreCase("citizen").orElseThrow().getPassword()));

        mockMvc.perform(post("/api/auth/recover/username").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"registeredEmailOrMobile\":\"citizen@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("citizen"));
        mockMvc.perform(post("/api/auth/recover/username").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"registeredEmailOrMobile\":\"unknown@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("RECOVERY_DETAILS_MISMATCH"));
    }

    private AppUser user(String username, Role role) {
        String mobile = "017" + String.format("%08d", mobileSerial++);
        return new AppUser(username, username.equals("citizen") ? "Citizen Account" : username,
                username + "@example.com", mobile,
                passwordEncoder.encode(PASSWORD), role);
    }

    private RescueTeam createActiveTeam(String name, String district, AppUser leaderAccount) {
        RescueTeam team = rescueTeamRepository.save(new RescueTeam(name, district, leaderAccount));
        List<RescueTeamMember> members = new java.util.ArrayList<>();
        RescueTeamMember leader = new RescueTeamMember(team, leaderAccount);
        team.addMember(leader);
        members.add(rescueTeamMemberRepository.save(leader));
        for (int index = 2; index <= 5; index++) {
            AppUser memberAccount = user(leaderAccount.getUsername() + "-member-" + index, Role.RESCUE_TEAM);
            userRepository.save(memberAccount);
            RescueTeamMember member = new RescueTeamMember(team, memberAccount);
            team.addMember(member);
            members.add(rescueTeamMemberRepository.save(member));
        }

        members.forEach(RescueTeamMember::activate);
        rescueTeamMemberRepository.saveAll(members);
        team.activate(members.getFirst());
        return rescueTeamRepository.save(team);
    }
}
