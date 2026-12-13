package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.JwtTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.filters.JwtAuthenticationFilter;

/**
 * Configuración de seguridad de la aplicación.
 *
 * Desactiva la seguridad basada en sesiones de Spring Boot (la aplicación es
 * stateless y usa JWT) y registra el {@link JwtAuthenticationFilter} para
 * validar los tokens de acceso en cada petición.
 *
 * Rutas públicas (sin autenticación):
 *   - POST /auth/signin
 *
 * Rutas protegidas (requieren token válido):
 *   - Cualquier otra ruta bajo /session/** y demos
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(
		HttpSecurity http,
		JwtAuthenticationFilter jwtAuthenticationFilter
	) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.sessionManagement(session -> session
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
			)
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/auth/signin", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",  "/seed/**").permitAll()
				.anyRequest().authenticated()
			)
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public JwtAuthenticationFilter jwtAuthenticationFilter(
		JwtTokenPort jwtTokenPort,
		SessionRepository sessionRepository
	) {
		return new JwtAuthenticationFilter(jwtTokenPort, sessionRepository);
	}
}
