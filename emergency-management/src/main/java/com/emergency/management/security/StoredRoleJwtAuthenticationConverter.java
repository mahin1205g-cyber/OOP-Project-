/**
 * CLASS: StoredRoleJwtAuthenticationConverter
 * PURPOSE: Converts a valid signed JWT into an authentication using the account's current database role.
 * OOP CONCEPTS: Implements Spring's Converter abstraction and overrides convert() (runtime polymorphism);
 * constructor-based dependency injection supplies AccountDetailsService; encapsulation hides authority construction.
 * INTERACTION: SecurityConfig installs it in the resource-server chain; each request reloads the subject account.
 * WHY IT EXISTS: Revoked ADMIN privileges and disabled accounts must not retain access through an old JWT role claim.
 * বাংলা: JWT signature ঠিক থাকলেও প্রতিটি request-এ database role যাচাই করে।
 */
package com.emergency.management.security;

import com.emergency.management.user.AppUser;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public class StoredRoleJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final AccountDetailsService accountDetailsService;

    public StoredRoleJwtAuthenticationConverter(AccountDetailsService accountDetailsService) {
        this.accountDetailsService = accountDetailsService;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        AppUser account = accountDetailsService.loadUserByUsername(jwt.getSubject());
        if (!account.isEnabled()) throw new BadCredentialsException("This account is disabled.");
        return new UsernamePasswordAuthenticationToken(account, null, account.getAuthorities());
    }
}
