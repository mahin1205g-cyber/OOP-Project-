/**
 * CLASS: RecoveryService
 * PURPOSE: Recovers an account by matching the submitted registered identity details.
 * OOP CONCEPTS: Encapsulation keeps recovery rules inside this service; composition uses UserRepository
 * and PasswordEncoder; constructor injection supplies those collaborators; exception handling reports mismatches.
 * INTERACTION: AuthController delegates recovery requests here; UserRepository loads accounts and BCrypt
 * PasswordEncoder stores the replacement password hash.
 * WHY IT EXISTS: Keeps account recovery business rules outside HTTP controllers.
 * বাংলা: নিবন্ধিত তথ্য মিলিয়ে username দেখায় বা BCrypt দিয়ে password বদলায়।
 */
package com.emergency.management.auth.service;

import com.emergency.management.auth.dto.PasswordRecoveryRequest;
import com.emergency.management.auth.dto.UsernameRecoveryRequest;
import com.emergency.management.auth.dto.UsernameRecoveryResponse;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecoveryService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RecoveryService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void recoverPassword(PasswordRecoveryRequest request) {
        checkBcryptLength(request.newPassword());
        AppUser account = userRepository.findByUsernameIgnoreCase(request.registeredUsername().trim())
                .filter(user -> matchesContact(user, request.registeredEmailOrMobile().trim()))
                .orElseThrow(this::detailsMismatch);
        account.changePasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional(readOnly = true)
    public UsernameRecoveryResponse recoverUsername(UsernameRecoveryRequest request) {
        String fullName = request.fullName().trim();
        String contact = request.registeredEmailOrMobile().trim();
        Optional<AppUser> account = isEmail(contact)
                ? userRepository.findByFullNameIgnoreCaseAndEmailIgnoreCase(fullName, contact)
                : userRepository.findByFullNameIgnoreCaseAndMobileNumber(fullName, normalizeMobile(contact));
        return account.map(user -> new UsernameRecoveryResponse(user.getUsername()))
                .orElseThrow(this::detailsMismatch);
    }

    private boolean matchesContact(AppUser user, String contact) {
        return isEmail(contact) ? user.getEmail().equalsIgnoreCase(contact)
                : user.getMobileNumber().equals(normalizeMobile(contact));
    }

    private boolean isEmail(String value) {
        return value.contains("@");
    }

    private String normalizeMobile(String mobile) {
        String normalized = mobile.replace(" ", "").replace("-", "");
        if (normalized.startsWith("+880")) return normalized;
        if (normalized.startsWith("880")) return "+" + normalized;
        if (normalized.startsWith("0")) return "+88" + normalized;
        return normalized;
    }

    private void checkBcryptLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG",
                    "Password must be at most 72 UTF-8 bytes.");
        }
    }

    private BusinessRuleException detailsMismatch() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "RECOVERY_DETAILS_MISMATCH",
                "The recovery details do not match an account.");
    }
}
