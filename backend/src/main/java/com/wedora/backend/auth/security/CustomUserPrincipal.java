package com.wedora.backend.auth.security;

import com.wedora.backend.user.entity.SystemRole;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.user.entity.UserStatus;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserPrincipal implements UserDetails {
    private final Long userId;
    private final String fullName;
    private final String email;
    private final String password;
    private final String avatarUrl;
    private final SystemRole systemRole;
    private final UserStatus status;
    private final Collection<? extends GrantedAuthority> authorities;

    private CustomUserPrincipal(
            Long userId,
            String fullName,
            String email,
            String password,
            String avatarUrl,
            SystemRole systemRole,
            UserStatus status
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.avatarUrl = avatarUrl;
        this.systemRole = systemRole;
        this.status = status;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + systemRole.name()));
    }

    public static CustomUserPrincipal from(User user) {
        return new CustomUserPrincipal(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPassword(),
                user.getAvatarUrl(),
                user.getSystemRole(),
                user.getStatus()
        );
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.INACTIVE;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE;
    }
}
