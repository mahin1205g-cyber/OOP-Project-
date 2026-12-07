/**
 * CLASS: JwtTokenService
 * PURPOSE: Issues short-lived signed bearer tokens with the account role loaded from persistence.
 * OOP CONCEPTS: Encapsulation keeps token construction in one service; constructor-based dependency injection
 * supplies JwtEncoder and RescueTeamMemberRepository; the persisted membership association derives leader access.
 * INTERACTION: AuthService calls it only after AuthenticationManager verifies credentials and stored role.
 * WHY IT EXISTS: Subsequent API calls need a verifiable server-signed identity and authority.
 * বাংলা: যাচাইকৃত account-এর database role দিয়ে মেয়াদযুক্ত JWT তৈরি করে।
 */
package com.emergency.management.auth.service;

import com.emergency.management.auth.dto.AuthTokenResponse;
import com.emergency.management.auth.dto.AuthenticatedUserResponse;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.user.AppUser;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;


@Service
public class JwtTokenService {
    private final JwtEncoder jwtEncoder;
    private final RescueTeamMemberRepository teamMemberRepository;
    private final long expirationSeconds;

    public JwtTokenService(JwtEncoder jwtEncoder, RescueTeamMemberRepository teamMemberRepository,
                           @Value("${serms.jwt.expiration-seconds}") long expirationSeconds) {
        this.jwtEncoder = jwtEncoder;
        this.teamMemberRepository = teamMemberRepository;
        this.expirationSeconds = expirationSeconds;
    }

    public AuthTokenResponse issueFor(AppUser account) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("serms")
                .subject(account.getUsername())
                .audience(List.of("serms-frontend"))
                .issuedAt(now)
                .notBefore(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .claim("roles", List.of(account.getRole().name()))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        RescueTeamMember membership = teamMemberRepository.findByMemberAndActiveTrue(account).orElse(null);
        boolean teamLeader = membership != null && membership.getTeam().getLeaderMemberId() != null
                && membership.getId().equals(membership.getTeam().getLeaderMemberId());
        AuthenticatedUserResponse user = new AuthenticatedUserResponse(
                account.getId(), account.getUsername(), account.getFullName(), account.getRole(), teamLeader);
        return new AuthTokenResponse(token, "Bearer", expirationSeconds, user);
    }
}
