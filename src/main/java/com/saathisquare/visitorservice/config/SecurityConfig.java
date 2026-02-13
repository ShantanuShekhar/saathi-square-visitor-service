package com.saathisquare.visitorservice.config;

import com.saathisquare.visitorservice.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CorrelationIdFilter correlationIdFilter;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CorrelationIdFilter correlationIdFilter, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.correlationIdFilter = correlationIdFilter;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public health check endpoints
                .requestMatchers("/actuator/**", "/health").permitAll()
                
                // Visitor endpoints - requires authentication
                .requestMatchers("/api/visitors").hasAnyRole("ADMIN", "USER", "MANAGER", "RWA", "GUARD")
                .requestMatchers("/api/visitors/**").hasAnyRole("ADMIN", "USER", "MANAGER", "RWA", "GUARD")
                
                // Guard/Admin-only endpoints
                .requestMatchers("/api/visitors/**/approve").hasAnyRole("ADMIN", "RWA", "GUARD", "MANAGER")
                .requestMatchers("/api/visitors/**/reject").hasAnyRole("ADMIN", "RWA", "GUARD", "MANAGER")
                .requestMatchers("/api/visitors/**/check-in").hasAnyRole("ADMIN", "RWA", "GUARD", "MANAGER")
                .requestMatchers("/api/visitors/**/check-out").hasAnyRole("ADMIN", "RWA", "GUARD", "MANAGER")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(correlationIdFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

