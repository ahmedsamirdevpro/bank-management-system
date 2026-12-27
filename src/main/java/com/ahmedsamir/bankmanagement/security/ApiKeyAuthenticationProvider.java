package com.ahmedsamir.bankmanagement.security;

import java.util.List;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public final class ApiKeyAuthenticationProvider implements AuthenticationProvider {

    private static final String EXPECTED_API_KEY = "bank-demo-key-2026";

    @Override
    public Authentication authenticate(Authentication authentication) {

        ApiKeyAuthenticationToken token = (ApiKeyAuthenticationToken) authentication;

        String providedKey = (String) token.getCredentials();

        if (providedKey == null || !EXPECTED_API_KEY.equals(providedKey)) {
            throw new BadCredentialsException("Invalid API key");
        }

        return ApiKeyAuthenticationToken.authenticated("api-key-client", List.of(new SimpleGrantedAuthority("API_KEY")));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return ApiKeyAuthenticationToken.class.isAssignableFrom(authentication);
    }
}