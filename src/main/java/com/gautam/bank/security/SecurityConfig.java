package com.gautam.bank.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


import com.gautam.bank.service.AppUserDetailsService;


@Configuration
public class SecurityConfig {
    

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {

        http
          .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
        .authenticationProvider(authenticationProvider)
        .addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        )
        .exceptionHandling(exception -> exception
            .authenticationEntryPoint((request, response, authException) ->
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized")
            )
        )
        .authorizeHttpRequests(auth -> auth.requestMatchers("/api/auth/register","/api/auth/login", "/error", "/h2-console/**", "/api/health").permitAll()
        .requestMatchers("/api/admin/**").hasRole("ADMIN")

        .requestMatchers("/api/employee/**")
            .hasAnyRole("ADMIN", "EMPLOYEE")

        // Staff only: these endpoints can reach ANY customer's data.
        .requestMatchers("/api/customers/**", "/api/accounts/**", "/api/transactions/**")
            .hasAnyRole("ADMIN", "EMPLOYEE")

        // Customers only: these endpoints return only the logged-in customer's own data.
        .requestMatchers("/api/customer/**")
            .hasRole("CUSTOMER")

            .anyRequest().authenticated());

            return http.build();
        }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
        AppUserDetailsService appUserDetailsService
    ) 
    {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(appUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

   
}
