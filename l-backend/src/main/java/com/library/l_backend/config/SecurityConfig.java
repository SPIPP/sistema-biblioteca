package com.library.l_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.library.l_backend.security.SecurityExceptionHandler;
import com.library.l_backend.security.jwt.JwtAuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.Customizer;
import org.springframework.security.authorization.AuthorizationDecision;
import com.library.l_backend.security.services.PermisoService;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthenticationFilter jwtFilter,
                                           SecurityExceptionHandler securityHandler,
                                           PermisoService permisoService) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(securityHandler)
                        .accessDeniedHandler(securityHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login", "/api/public/**").permitAll()
                        // Cada módulo exige que algún rol del usuario incluya su proceso
                        .requestMatchers("/api/personal/**").access(requiereProceso(permisoService, "/per"))
                        .requestMatchers("/api/areas/**").access(requiereProceso(permisoService, "/are"))
                        .requestMatchers("/api/editoriales/**").access(requiereProceso(permisoService, "/edi"))
                        .requestMatchers("/api/tipos/**").access(requiereProceso(permisoService, "/tip"))
                        .requestMatchers("/api/autores/**").access(requiereProceso(permisoService, "/aut"))
                        .requestMatchers("/api/textos/**").access(requiereProceso(permisoService, "/tex"))
                        .requestMatchers("/api/ejemplares/**").access(requiereProceso(permisoService, "/eje"))
                        .requestMatchers("/api/prestamos/**").access(requiereProceso(permisoService, "/pre"))
                        .requestMatchers("/api/devoluciones/**").access(requiereProceso(permisoService, "/dev"))
                        .requestMatchers("/api/anulaciones/**").access(requiereProceso(permisoService, "/anu"))
                        .requestMatchers("/api/roles/**").access(requiereProceso(permisoService, "/rol"))
                        .requestMatchers("/api/menus/**").access(requiereProceso(permisoService, "/men"))
                        .requestMatchers("/api/asignacion-procesos/**").access(requiereProceso(permisoService, "/apm"))
                        .requestMatchers("/api/asignacion-menus/**").access(requiereProceso(permisoService, "/amr"))
                        .requestMatchers("/api/asignacion-roles/**").access(requiereProceso(permisoService, "/aru"))
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private AuthorizationManager<RequestAuthorizationContext> requiereProceso(PermisoService permisoService,
                                                                              String enlace) {
        return (authentication, contexto) ->
                new AuthorizationDecision(permisoService.tieneAcceso(authentication.get().getName(), enlace));
    }
}