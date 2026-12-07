/**
 * CLASS: AccountDetailsService
 * PURPOSE: Loads the persisted account used by Spring Security password authentication.
 * OOP CONCEPTS: Implements UserDetailsService and overrides its method (runtime polymorphism);
 * constructor injection composes the service with UserRepository.
 * INTERACTION: DaoAuthenticationProvider asks it for username/email login credentials.
 * WHY IT EXISTS: Authentication must read the actual stored password hash and role.
 * বাংলা: database account দিয়ে Spring Security login যাচাই করে।
 */
package com.emergency.management.security;

import com.emergency.management.user.AppUser;
import com.emergency.management.user.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class AccountDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public AccountDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public AppUser loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        return userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Account not found."));
    }
}
