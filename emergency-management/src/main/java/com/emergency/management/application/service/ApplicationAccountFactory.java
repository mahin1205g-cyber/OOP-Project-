/**
 * CLASS: ApplicationAccountFactory
 * PURPOSE: Validates account identity, hashes submitted passwords, and creates accounts with server-selected roles.
 * OOP CONCEPTS: Encapsulation centralizes account construction and uniqueness checks; constructor-based dependency
 * injection supplies UserRepository and PasswordEncoder abstractions; each new account receives a server-selected Role.
 * INTERACTION: Rescue-team application services create approved rescue accounts; AdminAccountService creates ADMIN
 * accounts through the initial setup or authenticated Admin Dashboard workflows.
 * WHY IT EXISTS: Account creation rules stay consistent, and raw passwords are never persisted.
 * বাংলা: account তৈরি, পরিচয় যাচাই এবং BCrypt password hash একই জায়গায় নিয়ন্ত্রণ করে।
 */
package com.emergency.management.application.service;

import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.application.domain.AbstractAccountApplication;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ApplicationAccountFactory {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ApplicationAccountFactory(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser create(String fullName, String username, String email, String mobileNumber,
            String passwordHash, Role serverSelectedRole) {
        validateIdentity(fullName, username, email, mobileNumber);
        ensureIdentityAvailable(username, email, mobileNumber);
        return userRepository.saveAndFlush(new AppUser(normalizeUsername(username), fullName.trim(),
                normalizeEmail(email), normalizeMobile(mobileNumber), passwordHash, serverSelectedRole));
    }

    public ApplicationAccountCandidate prepareApplicant(String fullName, String username, String email,
            String mobileNumber, String rawPassword, Role requestedRole) {
        requireRescueApplicationRole(requestedRole);
        validateIdentity(fullName, username, email, mobileNumber);
        String normalizedUsername = normalizeUsername(username);
        String normalizedEmail = normalizeEmail(email);
        String normalizedMobile = normalizeMobile(mobileNumber);
        Optional<AppUser> byUsername = userRepository.findByUsernameIgnoreCase(normalizedUsername);
        Optional<AppUser> byEmail = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (byUsername.isPresent() || byEmail.isPresent()) {
            AppUser existing = byUsername.orElseGet(byEmail::orElseThrow);
            boolean sameAccount = byUsername.isPresent() && byEmail.isPresent()
                    && byUsername.get().getId().equals(byEmail.get().getId());
            boolean verified = sameAccount
                    && existing.getMobileNumber().equals(normalizedMobile)
                    && passwordEncoder.matches(rawPassword, existing.getPassword());
            if (!verified) throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_CREDENTIAL_MISMATCH",
                    "The existing account details and password could not be verified.");
            if (existing.getRole() == Role.ADMIN || existing.getRescueTeam() != null) {
                throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_ROLE_CONFLICT",
                        "This account cannot be changed to the requested account type.");
            }
            return new ApplicationAccountCandidate(normalizedUsername, normalizedEmail, normalizedMobile, null, existing);
        }
        if (userRepository.existsByMobileNumber(normalizedMobile)) {
            throw conflict("MOBILE_TAKEN", "This mobile number is already in use.");
        }
        return new ApplicationAccountCandidate(normalizedUsername, normalizedEmail, normalizedMobile,
                encodeSubmittedPassword(rawPassword), null);
    }

    public AppUser createApprovedAccount(AbstractAccountApplication application, Role requestedRole) {
        requireRescueApplicationRole(requestedRole);
        AppUser existing = application.getApplicantAccount();
        if (existing == null) {
            if (application.getPasswordHash() == null) throw new IllegalStateException("New applicants need a stored BCrypt hash.");
            return create(application.getFullName(), application.getUsername(), application.getEmail(),
                    application.getMobileNumber(), application.getPasswordHash(), requestedRole);
        }
        if (existing.getRole() == Role.ADMIN || existing.getRescueTeam() != null) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "APPLICATION_ROLE_CONFLICT",
                    "This account cannot be changed to the requested account type.");
        }
        existing.changeRoleAfterApplicationApproval(requestedRole);
        existing.enable();
        return userRepository.saveAndFlush(existing);
    }

    public String encodeSubmittedPassword(String password) {
        if (password == null || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG",
                    "Password must be at most 72 UTF-8 bytes.");
        }
        if (!password.matches("(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}")) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "WEAK_PASSWORD",
                    "Password must use at least ten characters with upper and lower case, a number, and a symbol.");
        }
        return passwordEncoder.encode(password);
    }

    private void requireRescueApplicationRole(Role requestedRole) {
        if (requestedRole != Role.RESCUE_TEAM) {
            throw new IllegalArgumentException("Rescue applications can create RESCUE_TEAM accounts only.");
        }
    }

    public void ensureIdentityAvailable(String username, String email, String mobileNumber) {
        if (userRepository.existsByUsernameIgnoreCase(normalizeUsername(username))) {
            throw conflict("USERNAME_TAKEN", "This username is already in use.");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizeEmail(email))) {
            throw conflict("EMAIL_TAKEN", "This email is already in use.");
        }
        if (userRepository.existsByMobileNumber(normalizeMobile(mobileNumber))) {
            throw conflict("MOBILE_TAKEN", "This mobile number is already in use.");
        }
    }

    public String normalizeUsername(String value) { return value.trim().toLowerCase(Locale.ROOT); }
    public String normalizeEmail(String value) { return value.trim().toLowerCase(Locale.ROOT); }

    private void validateIdentity(String fullName, String username, String email, String mobileNumber) {
        if (fullName == null || username == null || email == null || mobileNumber == null) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "INVALID_ACCOUNT_PROFILE",
                    "Provide a valid name, username, email, and Bangladesh mobile number.");
        }
        String normalizedMobile = normalizeMobile(mobileNumber);
        if (fullName.isBlank() || !username.matches("[A-Za-z0-9._-]{3,40}")
                || !email.matches("(?i)^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || !normalizedMobile.matches("\\+8801[3-9][0-9]{8}")) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "INVALID_ACCOUNT_PROFILE",
                    "Provide a valid name, username, email, and Bangladesh mobile number.");
        }
    }

    public String normalizeMobile(String mobile) {
        if (mobile == null) return "";
        String compact = mobile.replace(" ", "").replace("-", "");
        if (compact.startsWith("+880")) return compact;
        if (compact.startsWith("880")) return "+" + compact;
        return "+88" + compact;
    }

    private BusinessRuleException conflict(String code, String message) {
        return new BusinessRuleException(HttpStatus.CONFLICT, code, message);
    }
}
