package com.ifocus.ifocus.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ifocus.ifocus.service.AdminTokenService;
import com.ifocus.ifocus.repository.RevokedTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AdminTokenService adminTokenService,
            RevokedTokenRepository revokedTokenRepository) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Desabilita CSRF para APIs REST
            .httpBasic(httpBasic -> httpBasic.disable())
            .formLogin(formLogin -> formLogin.disable())
            .logout(logout -> logout.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Não guarda sessão no servidor (ideal para JWT/Moodle)
            .authorizeHttpRequests(authorize -> authorize
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/user_admin/login", "/api/user_admin/login").permitAll()
                .requestMatchers("/user_admin/**", "/api/user_admin/**").hasRole("ADMIN")
                // Lista de feedbacks contem dados de todos os usuarios: somente administradores.
                .requestMatchers("/feedbacks/listar").hasRole("ADMIN")
                .requestMatchers(
                    "/usuario/**",
                    "/disciplina/**",
                    "/participantes/**",
                    "/turma/listar",
                    "/turma/cadastrar",
                    "/api/turma/listar",
                    "/api/turma/cadastrar").hasRole("ADMIN")
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/password-reset/request",
                    "/api/auth/password-reset/confirm",
                    "/ping").permitAll()
                .anyRequest().authenticated()
            )
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .addFilterBefore(
                    new AdminJwtAuthenticationFilter(adminTokenService, revokedTokenRepository),
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Encoder seguro para criptografar as senhas no banco (NF011)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            throw new UsernameNotFoundException("O backend aceita somente autenticação por token.");
        };
    }
}
