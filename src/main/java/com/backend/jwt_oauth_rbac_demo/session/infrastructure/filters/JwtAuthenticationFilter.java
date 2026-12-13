package com.backend.jwt_oauth_rbac_demo.session.infrastructure.filters;

import java.io.IOException;
import java.time.Instant;
import java.util.Collections;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.JwtTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.JwtTokenClaims;

/**
 * Filtro de autenticación JWT.
 *
 * Intercepta cada petición HTTP, extrae el token de acceso del encabezado
 * {@code Authorization: Bearer <token>}, valida su firma y expiración mediante
 * {@link JwtTokenPort}, y confirma que la sesión siga activa mediante
 * {@link SessionRepository.isActive(...)}.
 *
 * Si la validación es exitosa, establece la autenticación en el
 * {@link org.springframework.security.core.context.SecurityContext} para que
 * los controladores puedan acceder a ella. Si falla, responde con HTTP 401.
 *
 * Las rutas públicas (ej. {@code /auth/signin}) deben excluirse en
 * {@link SecurityConfig}.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final String AUTH_HEADER = "Authorization";
	private static final String BEARER_PREFIX = "Bearer ";

	private final JwtTokenPort jwtTokenPort;
	private final SessionRepository sessionRepository;

	public JwtAuthenticationFilter(JwtTokenPort jwtTokenPort, SessionRepository sessionRepository) {
		this.jwtTokenPort = jwtTokenPort;
		this.sessionRepository = sessionRepository;
	}

	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) throws ServletException, IOException {

		final String authHeader = request.getHeader(AUTH_HEADER);

		if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
			filterChain.doFilter(request, response);
			return;
		}

		final String jwt = authHeader.substring(BEARER_PREFIX.length());

		try {
			final JwtTokenClaims claims = jwtTokenPort.validate(jwt);

			final Code sessionCode = claims.sessionCode();
			final Code tokenId = claims.tokenId();
			final Instant now = Instant.now();

			final boolean sessionActive = sessionRepository.isActive(sessionCode, tokenId, now);

			if (sessionActive) {
				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
					claims.subject().value(),
					null,
					Collections.emptyList()
				);
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authToken);
			} else {
				SecurityContextHolder.clearContext();
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.getWriter().write("{\"error\":\"La sesión no está activa o el token ha expirado\"}");
				response.setContentType("application/json");
				return;
			}
		} catch (Exception e) {
			SecurityContextHolder.clearContext();
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.getWriter().write("{\"error\":\"Token de acceso inválido o expirado\"}");
			response.setContentType("application/json");
			return;
		}

		filterChain.doFilter(request, response);
	}
}
