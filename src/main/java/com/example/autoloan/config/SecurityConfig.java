package com.example.autoloan.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder () {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager detailsManager (PasswordEncoder encoder){
        UserDetails user = User.withUsername("user").password(encoder.encode("userpass")).roles("USER").build();

        UserDetails admin = User.withUsername("ADMIN").password(encoder.encode("adminpass")).roles("ADMIN").build();

        return new InMemoryUserDetailsManager(user,admin);
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity security)throws Exception{
        security.csrf(csrf-> csrf.disable())
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth-> auth
                        .requestMatchers(HttpMethod.POST, "/api/loan-applications").authenticated()
                        .requestMatchers(HttpMethod.GET,"/api/loan-applications").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,"/api/loan-applications/**").authenticated()
                        .anyRequest().permitAll());
        return security.build();
    }
}
