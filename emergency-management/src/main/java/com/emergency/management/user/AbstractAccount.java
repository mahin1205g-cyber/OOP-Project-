/**
 * ABSTRACT CLASS: AbstractAccount
 * PURPOSE: Supplies common private account identity and Spring Security behavior to persisted SERMS accounts.
 * OOP CONCEPTS: Abstraction declares getRole() without choosing a role; encapsulation keeps fields private and
 * exposes controlled methods; AppUser inherits this behavior and overrides getRole().
 * OOP EXAMPLE: getAuthorities() calls getRole(); at runtime AppUser.getRole() supplies the stored role.
 * INTERACTION: AppUser extends it, persists its fields through JPA, and supplies the stored Role value.
 * WHY IT EXISTS: Common login behavior belongs in one reusable base while role data stays explicit.
 * বাংলা: সব account-এর নিরাপদ identity behavior-এর abstract ভিত্তি।
 */
package com.emergency.management.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


@MappedSuperclass
public abstract class AbstractAccount implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String username;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, unique = true, length = 20)
    private String mobileNumber;

    @JsonIgnore
    @Column(nullable = false, name = "password_hash", length = 100)
    private String passwordHash;

    @Column(nullable = false)
    private boolean enabled = true;

    protected AbstractAccount() {
    }

    protected AbstractAccount(String username, String fullName, String email,
                              String mobileNumber, String passwordHash) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.passwordHash = passwordHash;
    }

    public abstract Role getRole();

    public Long getId() { return id; }
    @Override public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getMobileNumber() { return mobileNumber; }

    @Override
    @JsonIgnore
    public String getPassword() { return passwordHash; }

    public void changePasswordHash(String encodedPassword) { this.passwordHash = encodedPassword; }
    public void disable() { this.enabled = false; }
    public void enable() { this.enabled = true; }
    @Override public boolean isEnabled() { return enabled; }

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + getRole().name()));
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
}
