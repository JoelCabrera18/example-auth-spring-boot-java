package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;


import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidAccessTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.JwtTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.JwtTokenClaims;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Implementación del puerto de validación de JWT usando JJWT.
 *
 * Verifica la firma del token con la misma clave secreta usada para emitirlo
 * ({@code jwt.secret}) y comprueba que no haya expirado ({@code exp}).
 * Si la firma no coincide o el token está expirado, lanza
 * {@link InvalidAccessTokenException}.
 */
@Component
public class JwtTokenValidatorImpl extends JwtTokenPort {

	private final SecretKey key;

	public JwtTokenValidatorImpl(
		@Value("${jwt.secret:cambiar-por-una-clave-secreta-muy-larga-en-produccion}") String secret
	) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public JwtTokenClaims validate(String token) {
		if (token == null || token.isBlank()) {
			throw new InvalidAccessTokenException("El token de acceso no puede ser nulo ni vacío");
		}

		try {
			Claims claims = Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();

			Code subject = new Code(claims.getSubject());
			Code sessionCode = new Code(claims.get("sid", String.class));
			Code tokenId = new Code(claims.getId());
			AuthenticationType authenticationType = AuthenticationType.valueOf(claims.get("auth", String.class));
			Instant issuedAt = claims.getIssuedAt().toInstant();
			Instant expiresAt = claims.getExpiration().toInstant();

			return new JwtTokenClaims(
				subject, sessionCode, tokenId, authenticationType, issuedAt, expiresAt
			);

		} catch (ExpiredJwtException e) {
			throw new InvalidAccessTokenException("El token de acceso ha expirado", e);
		} catch (MalformedJwtException e) {
			throw new InvalidAccessTokenException("El token de acceso tiene un formato inválido", e);
		} catch (IllegalArgumentException e) {
			throw new InvalidAccessTokenException("El token de acceso es inválido", e);
		}
	}
}
