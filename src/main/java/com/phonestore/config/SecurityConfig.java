package com.phonestore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
            .antMatchers(
                "/",
                "/home",
                "/products",
                "/product/**",
                "/login",
                "/register",
                "/css/**",
                "/js/**",
                "/images/**",
                "/api/products/**",
                "/api/users/register",
                "/api/orders/cart/add/**"
            ).permitAll()
            .antMatchers("/api/orders/my-orders", "/api/orders/checkout").authenticated()
            .antMatchers("/api/orders/**", "/api/users/**").hasRole("ADMIN")
                .antMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/login")
            .defaultSuccessUrl("/", true)
                .permitAll()
                .and()
                .logout()
            .logoutSuccessUrl("/login?logout")
                .permitAll()
                .and()
                .csrf()
                    .ignoringAntMatchers("/api/**", "/logout")
                .and()
                .cors();
        
        return http.build();
    }
}
