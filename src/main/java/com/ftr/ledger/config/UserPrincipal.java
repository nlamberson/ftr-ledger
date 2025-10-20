package com.ftr.ledger.config;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;

@Getter
public class UserPrincipal implements UserDetails {
    private final String username;
    private final UUID userId;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String username, UUID userId, Collection<? extends GrantedAuthority> authorities) {
        this.username = Objects.requireNonNull(username, "username cannot be null");
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.authorities = new ArrayList<>(Objects.requireNonNull(authorities, "authorities cannot be null"));
    }

    @Override
    public String getPassword() {
        return null; // Not used for JWT
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
