package com.javashopping.auth.security;

import com.javashopping.common.enums.StatusEnum;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AuthenticatedUser implements UserDetails {

    private final Long id;
    private final String username;
    private final String nickname;
    private final String passwordHash;
    private final String salt;
    private final StatusEnum status;
    private final List<String> roleCodes;

    public AuthenticatedUser(
            Long id,
            String username,
            String nickname,
            String passwordHash,
            String salt,
            StatusEnum status,
            List<String> roleCodes
    ) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.status = status;
        this.roleCodes = roleCodes;
    }

    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getSalt() {
        return salt;
    }

    public List<String> getRoleCodes() {
        return roleCodes;
    }

    public boolean isAdmin() {
        return roleCodes.contains("ADMIN");
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roleCodes.stream()
                .filter(Objects::nonNull)
                .map(roleCode -> new SimpleGrantedAuthority("ROLE_" + roleCode))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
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
        return status == StatusEnum.ENABLE;
    }
}
