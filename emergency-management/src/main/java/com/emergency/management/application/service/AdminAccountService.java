/**
 * CLASS: AdminAccountService
 * PURPOSE: Owns atomic first-admin setup and authenticated creation of additional ADMIN accounts.
 * OOP CONCEPTS: Encapsulation keeps role assignment and account rules in one service; constructor-based dependency
 * injection supplies repository, factory, and EntityManager collaborators; transactions protect account creation.
 * INTERACTION: AdminSetupController serves first-admin setup; AdminAccountController serves authenticated admins;
 * ApplicationAccountFactory validates unique identity and hashes passwords through the configured BCrypt encoder.
 * WHY IT EXISTS: The first ADMIN must be created once from the website, then only an existing ADMIN can add peers.
 * বাংলা: প্রথম Admin setup atomically করে এবং পরের Admin-দের authenticated dashboard থেকে তৈরি করে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.dto.AdminAccountResponse;
import com.emergency.management.application.dto.AdminSetupStatusResponse;
import com.emergency.management.application.dto.CreateAdminAccountRequest;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAccountService {
    private static final int FIRST_ADMIN_ADVISORY_LOCK_KEY = 1397052748;

    private final UserRepository userRepository;
    private final ApplicationAccountFactory accountFactory;
    private final EntityManager entityManager;

    public AdminAccountService(UserRepository userRepository, ApplicationAccountFactory accountFactory,
            EntityManager entityManager) {
        this.userRepository = userRepository;
        this.accountFactory = accountFactory;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public AdminSetupStatusResponse setupStatus() {
        return new AdminSetupStatusResponse(userRepository.countByRole(Role.ADMIN) == 0);
    }

    @Transactional
    public AdminAccountResponse createFirstAdmin(CreateAdminAccountRequest request) {
        acquireFirstAdminLock();
        if (userRepository.countByRole(Role.ADMIN) > 0) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "ADMIN_SETUP_CLOSED",
                    "The first-admin setup has already been completed.");
        }
        return createAdminAccount(request);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<AdminAccountResponse> listAdmins() {
        return userRepository.findAllByRole(Role.ADMIN).stream()
                .sorted(Comparator.comparing(AppUser::getId))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AdminAccountResponse createAdminForCurrentAdmin(CreateAdminAccountRequest request) {
        return createAdminAccount(request);
    }

    private AdminAccountResponse createAdminAccount(CreateAdminAccountRequest request) {
        String passwordHash = accountFactory.encodeSubmittedPassword(request.password());
        AppUser account = accountFactory.create(request.fullName(), request.username(), request.email(),
                request.mobileNumber(), passwordHash, Role.ADMIN);
        return toResponse(account);
    }

    private AdminAccountResponse toResponse(AppUser account) {
        return new AdminAccountResponse(account.getId(), account.getUsername(), account.getFullName(),
                account.getEmail(), account.getMobileNumber(), account.getRole(), account.isEnabled());
    }

    private void acquireFirstAdminLock() {
        // The lock is scoped to the surrounding transaction and serializes first-admin requests across instances.
        entityManager.createNativeQuery("SELECT pg_advisory_xact_lock(" + FIRST_ADMIN_ADVISORY_LOCK_KEY + ")")
                .getResultList();
    }
}
