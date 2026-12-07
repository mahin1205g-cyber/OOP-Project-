/**
 * CLASS: AuthenticatedUserService
 * PURPOSE: Resolves the current account from Spring Security's authenticated principal.
 * OOP CONCEPTS: Encapsulation hides SecurityContext lookup; constructor-based dependency injection supplies UserRepository.
 * INTERACTION: Citizen, admin, and rescue services use it instead of accepting actor/user ids from requests.
 * WHY IT EXISTS: A browser cannot impersonate another account by changing a submitted id.
 * বাংলা: request-এর user ID নয়, server-এর SecurityContext থেকে পরিচয় নেয়।
 */
package com.emergency.management.security;

import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthenticatedUserService {
    private final UserRepository userRepository;

    public AuthenticatedUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AppUser requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BusinessRuleException(HttpStatus.UNAUTHORIZED, "AUTHENTICATION_REQUIRED", "Sign in is required.");
        }
        return userRepository.findByUsernameIgnoreCase(authentication.getName())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.UNAUTHORIZED,
                        "ACCOUNT_NOT_FOUND", "The authenticated account is unavailable."));
    }
}
