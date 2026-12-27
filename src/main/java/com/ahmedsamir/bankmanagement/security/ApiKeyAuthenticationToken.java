package com.ahmedsamir.bankmanagement.security;

import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

public final class ApiKeyAuthenticationToken extends AbstractAuthenticationToken {

    private final String apiKey;
    private final String principal;

    public ApiKeyAuthenticationToken(String apiKey) {
        super((Collection<? extends GrantedAuthority>) null);
        this.apiKey = apiKey;
        this.principal = null;
    }

    private ApiKeyAuthenticationToken(String principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.apiKey = null;
        this.principal = principal;

        super.setAuthenticated(true);
    }

    public static ApiKeyAuthenticationToken authenticated(String principal, Collection<? extends GrantedAuthority> authorities) {
        return new ApiKeyAuthenticationToken(principal, authorities);
    }

    @Override
    public Object getCredentials() {
        return apiKey;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    @Override
    public void setAuthenticated(boolean authenticated) {
        if (authenticated) {
            throw new IllegalArgumentException("Use the authenticated factory method");
        }
        super.setAuthenticated(false);
    }
}