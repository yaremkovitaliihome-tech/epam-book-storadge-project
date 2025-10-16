package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // якщо немає логіки блокування по часу
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // якщо немає логіки блокування вручну
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // якщо пароль не має строку дії
    }

    @Override
    public boolean isEnabled() {
        return user.getEnabled(); // поле з entity User
    }

    public User getUser() {
        return user;
    }
}
