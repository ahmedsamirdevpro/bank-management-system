
package com.ahmedsamir.bankmanagement.config;

import java.util.Collection;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.ahmedsamir.bankmanagement.security.ApiKeyAuthenticationFilter;
import com.ahmedsamir.bankmanagement.security.ApiKeyAuthenticationProvider;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthorizationManager<RequestAuthorizationContext> bankLabAuthorizationManager) throws Exception {

        AuthenticationManager apiKeyAuthenticationManager = new ProviderManager(new ApiKeyAuthenticationProvider());

        ApiKeyAuthenticationFilter apiKeyFilter = new ApiKeyAuthenticationFilter(apiKeyAuthenticationManager);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(Customizer.withDefaults())

                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/api/demo/public").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/demo/basic").hasRole("USER")

                        .requestMatchers(HttpMethod.GET, "/api/demo/api-key").hasAuthority("API_KEY")

                        .requestMatchers(HttpMethod.POST, "/api/accounts").hasRole("USER")

                        .requestMatchers(HttpMethod.POST, "/api/transfers").hasAuthority("API_KEY")

                        .requestMatchers("/api/lab/public").permitAll()

                        .requestMatchers("/api/lab/admin", "/api/lab/admin/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/lab/pre-authorize", "/api/lab/post-authorize/**", "/api/lab/post-filter", "/api/lab/custom/**").hasAuthority("READ")

                        .requestMatchers(HttpMethod.POST, "/api/lab/write", "/api/lab/pre-filter").hasAuthority("WRITE")

                        .requestMatchers("/api/lab/manager/**").access(bankLabAuthorizationManager)

                        .anyRequest().permitAll()
                )

                .addFilterBefore(apiKeyFilter, BasicAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public static RoleHierarchy roleHierarchy() {

        return RoleHierarchyImpl.fromHierarchy("ROLE_ADMIN > ROLE_TELLER\n" + "ROLE_TELLER > ROLE_VIEWER");
    }

    @Bean
    public static MethodSecurityExpressionHandler
    methodSecurityExpressionHandler(RoleHierarchy roleHierarchy) {

        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();

        handler.setRoleHierarchy(roleHierarchy);

        return handler;
    }

    @Bean
    public AuthorizationManager<RequestAuthorizationContext>
    bankLabAuthorizationManager(RoleHierarchy roleHierarchy) {

        return (authenticationSupplier, context) -> {

            Authentication authentication = authenticationSupplier.get();

            if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {

                return new AuthorizationDecision(false);
            }

            String method = context.getRequest().getMethod();

            String requiredRole;

            switch (method) {
                case "GET":
                    requiredRole = "ROLE_VIEWER";
                    break;

                case "POST":
                case "PUT":
                case "PATCH":
                    requiredRole = "ROLE_TELLER";
                    break;

                case "DELETE":
                    requiredRole = "ROLE_ADMIN";
                    break;

                default:
                    requiredRole = null;
            }

            if (requiredRole == null) {
                return new AuthorizationDecision(false);
            }

            Collection<? extends GrantedAuthority> effectiveAuthorities = roleHierarchy.getReachableGrantedAuthorities(authentication.getAuthorities());

            boolean allowed = effectiveAuthorities.stream().anyMatch(authority ->
                            requiredRole.equals(authority.getAuthority()));

            return new AuthorizationDecision(allowed);
        };
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        UserDetails bankUser = User.withUsername("bank-user")
                .password(passwordEncoder.encode("Bank@12345"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("Admin@12345"))
                .authorities("ROLE_ADMIN", "READ", "WRITE", "DELETE")
                .build();

        UserDetails teller = User.withUsername("teller")
                .password(passwordEncoder.encode("Teller@12345"))
                .authorities("ROLE_TELLER", "READ", "WRITE")
                .build();

        UserDetails viewer = User.withUsername("viewer")
                .password(passwordEncoder.encode("Viewer@12345"))
                .authorities("ROLE_VIEWER", "READ")
                .build();

        return new InMemoryUserDetailsManager(bankUser, admin, teller, viewer);
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
