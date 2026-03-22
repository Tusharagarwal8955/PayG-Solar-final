package com.sunking.payg.config;

import com.sunking.payg.security.JsonAccessDeniedHandler;
import com.sunking.payg.security.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    /**
     * Demo users — replace with DB or IdP in production.
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {

        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin"))
                .roles("ADMIN")
                .build();
        UserDetails agent = User.withUsername("agent")
                .password(encoder.encode("agent"))
                .roles("AGENT")
                .build();
        return new InMemoryUserDetailsManager(admin, agent);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JsonAuthenticationEntryPoint authenticationEntryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h.frameOptions(frame -> frame.disable()))
                .httpBasic(Customizer.withDefaults())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/mock/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/api-docs",
                                "/api-docs/**",
                                "/h2-console/**")
                                .permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info")
                                .permitAll()
                        .requestMatchers("/actuator/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/customers")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/devices")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/devices/*/assign")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/customers", "/customers/*")
                                .hasAnyRole("ADMIN", "AGENT")
                        .requestMatchers(HttpMethod.GET, "/devices/*/status")
                                .hasAnyRole("ADMIN", "AGENT")
                        .requestMatchers(HttpMethod.GET, "/payments/*")
                                .hasAnyRole("ADMIN", "AGENT")
                        .requestMatchers(HttpMethod.POST, "/payments")
                                .hasAnyRole("ADMIN", "AGENT")
                        .anyRequest()
                                .authenticated());

        return http.build();
    }

}
