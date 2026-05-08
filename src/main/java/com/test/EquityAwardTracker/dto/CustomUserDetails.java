package com.test.EquityAwardTracker.dto;

import com.test.EquityAwardTracker.entity.Users;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final Users user;

    public CustomUserDetails(Users user) {
        this.user = user;
    }

    public Long getUserId() { return user.getId(); }
    public String getRole() { return user.getUserRole(); }
    public Long getOrganizationId() { return user.getOrganization().getId(); }

    public String getFirstname(){
        return user.getFirstName();
    }
    public String getLastName(){
        return user.getLastName();
    }

    public boolean getCanBuy(){
        return user.isCanBuy();
    }

    public boolean getCanSell(){
        return user.isCanSell();
    }

    public boolean getCanTrade(){
        return user.isCanTrade();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getUserRole()));
    }

    @Override
    public String getPassword() { return user.getPassword(); }

    @Override
    public String getUsername() { return user.getUsername(); }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() {
        return user.isActive();
    }
}