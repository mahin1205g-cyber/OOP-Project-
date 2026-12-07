/**
 * CLASS: RecoveryService
 * PURPOSE: Recovers an account by matching the submitted registered identity details.
 * OOP CONCEPTS: Encapsulation keeps recovery rules inside this service; constructor-based dependency injection
 * supplies UserRepository and PasswordEncoder abstractions; exception handling reports invalid matches safely.
 * INTERACTION: AuthController delegates recovery requests here; UserRepository loads accounts and BCrypt
 * PasswordEncoder stores the replacement password hash.
 * WHY IT EXISTS: Keeps account recovery business rules outside HTTP controllers.
 * বাংলা: শুধু নিবন্ধিত email/mobile মিলিয়ে username দেখায় বা BCrypt দিয়ে password বদলায়।
 */
package com.emergency.management.auth.service;

import com.emergency.management.auth.dto.PasswordRecoveryRequest;
import com.emergency.management.auth.dto.UsernameRecoveryRequest;
import com.emergency.management.auth.dto.UsernameRecoveryResponse;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
        AppUser account = findByContact(request.registeredEmailOrMobile().trim())
                .orElseThrow(this::detailsMismatch);
        account.changePasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional(readOnly = true)
    public UsernameRecoveryResponse recoverUsername(UsernameRecoveryRequest request) {
        Optional<AppUser> account = findByContact(request.registeredEmailOrMobile().trim());
        return account.map(user -> new UsernameRecoveryResponse(user.getUsername()))
                .orElseThrow(this::detailsMismatch);
    }

    private Optional<AppUser> findByContact(String contact) {
        if (isEmail(contact)) return userRepository.findByEmailIgnoreCase(contact);

        String normalized = normalizeMobile(contact);
        Set<String> mobileVariants = new LinkedHashSet<>();
        mobileVariants.add(contact);
        mobileVariants.add(normalized);
        mobileVariants.add(normalized.substring(1));
        if (normalized.startsWith("+880")) mobileVariants.add("0" + normalized.substring(4));
        List<AppUser> matches = userRepository.findAllByMobileNumberIn(new ArrayList<>(mobileVariants));
        return matches.size() == 1 ? Optional.of(matches.get(0)) : Optional.empty();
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
