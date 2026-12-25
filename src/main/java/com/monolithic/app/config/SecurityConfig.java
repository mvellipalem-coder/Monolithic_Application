
package com.monolithic.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Spring Security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Login and CSS access for everyone
                .requestMatchers(
                        "/login",
                        "/css/**"
                ).permitAll()

                // ADMIN and USER can view employees
                .requestMatchers(
                        HttpMethod.GET,
                        "/employees"
                ).hasAnyRole("ADMIN", "USER")

                // Only ADMIN can open add/edit employee pages
                .requestMatchers(
                        HttpMethod.GET,
                        "/employees/new",
                        "/employees/edit/**"
                ).hasRole("ADMIN")

                // Only ADMIN can create employees
                .requestMatchers(
                        HttpMethod.POST,
                        "/employees/**"
                ).hasRole("ADMIN")

                // Only ADMIN can update employees
                .requestMatchers(
                        HttpMethod.PUT,
                        "/employees/**"
                ).hasRole("ADMIN")

                // Only ADMIN can delete employees
                .requestMatchers(
                        HttpMethod.DELETE,
                        "/employees/**"
                ).hasRole("ADMIN")

                // ADMIN and USER can view all attendance
                .requestMatchers(
                        HttpMethod.GET,
                        "/attendance"
                ).hasAnyRole("ADMIN", "USER")

                // Only ADMIN can mark or update attendance
                .requestMatchers(
                        HttpMethod.POST,
                        "/attendance/mark"
                ).hasRole("ADMIN")

                // Only ADMIN can delete attendance
                .requestMatchers(
                        HttpMethod.POST,
                        "/attendance/delete/**"
                ).hasRole("ADMIN")

                // All other requests require login
                .anyRequest().authenticated()
            )

            // Login configuration
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
            )

            // Logout configuration
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}
