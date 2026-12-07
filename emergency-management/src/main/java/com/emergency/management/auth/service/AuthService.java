/**
 * CLASS: AuthService
 * PURPOSE: Implements citizen-only registration and username/email login using stored account roles.
 * OOP CONCEPTS: Encapsulation keeps policy in a service; constructor-based dependency injection supplies authentication,
 * encoding, token, and repository abstractions; AppUser is created through its constructor.
 * INTERACTION: AuthController delegates input here; SecurityConfig supplies BCrypt and AuthenticationManager.
 * WHY IT EXISTS: Public forms cannot create staff/admin accounts or grant the role selected in the browser.
 * বাংলা: citizen registration ও database role অনুযায়ী login পরিচালনা করে।
 */
package com.emergency.management.auth.service;

import com.emergency.management.auth.dto.AuthTokenResponse;
import com.emergency.management.auth.dto.LoginRequest;
import com.emergency.management.auth.dto.RegisterCitizenRequest;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public AuthTokenResponse registerCitizen(RegisterCitizenRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String mobile = normalizeMobile(request.mobileNumber());
        ensurePasswordFitsBcrypt(request.password());

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "USERNAME_TAKEN", "This username is already in use.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "EMAIL_TAKEN", "This email is already in use.");
        }
        if (userRepository.existsByMobileNumber(mobile)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MOBILE_TAKEN", "This mobile number is already in use.");
        }

        AppUser citizen = new AppUser(username, request.fullName().trim(), email, mobile,
                passwordEncoder.encode(request.password()), Role.CITIZEN);
        return jwtTokenService.issueFor(userRepository.save(citizen));
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(LoginRequest request) {
        Authentication authenticated;
        try {
            authenticated = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    request.usernameOrEmail().trim(), request.password()));
        } catch (AuthenticationException exception) {
            throw invalidCredentials();
        }

        AppUser account = (AppUser) authenticated.getPrincipal();
        if (account.getRole() != request.selectedRole()) {
            throw invalidCredentials();
        }
        return jwtTokenService.issueFor(account);
    }

    private BusinessRuleException invalidCredentials() {
        return new BusinessRuleException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                "The username/email, password, or selected account type is incorrect.");
    }

    private String normalizeMobile(String mobile) {
        String compact = mobile.replace(" ", "").replace("-", "");
        if (compact.startsWith("+880")) return compact;
        if (compact.startsWith("880")) return "+" + compact;
        return "+88" + compact;
    }

    private void ensurePasswordFitsBcrypt(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG",
                    "Password must be at most 72 UTF-8 bytes.");
        }
    }
}
