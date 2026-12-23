package com.example.product_service.configuration;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.product_service.filter.JwtFilter;

import lombok.AllArgsConstructor;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final JwtFilter filter;
       
    @Bean
    SecurityFilterChain securityChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                		.requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                	    .requestMatchers("/actuator/**", "/error").permitAll()
                	    .requestMatchers("/favicon.ico").permitAll()
                	    .requestMatchers("/api/user/**").hasAuthority("ROLE_USER")
                	    .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")
                	    .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    
    @Bean
    FilterRegistrationBean<JwtFilter> filterRegistrationBean(JwtFilter filter){
    	FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(filter);
    	registration.setEnabled(false);
    	return registration;
    }
    
}
