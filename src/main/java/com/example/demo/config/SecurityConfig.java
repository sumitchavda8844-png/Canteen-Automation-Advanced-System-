package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

import com.example.demo.service.UserService;

import lombok.AllArgsConstructor;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final UserService userService;

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers(
                            "/register",
                            "/cart/add/**",
                            "/cart/All-cart",
                            "/css/**",
                            "/login"
                    ).permitAll();
                    registry.requestMatchers(
                            "/ADMIN/**"
                    ).hasRole("ADMIN");
                    registry.anyRequest().authenticated();
                })
                .formLogin(form -> {
                    form.loginPage("/login").loginProcessingUrl("/login").permitAll();
                    form.defaultSuccessUrl("/HomePage", true);
                })
                .logout(logout -> logout.logoutSuccessUrl("/login"))
                .build();
    }
}
