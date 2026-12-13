package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.AccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Implementación del puerto de emisión de access token usando JWT (JJWT).
 *
 * Firma un JWT con los claims de {@link AccessTokenClaims} y devuelve un
 * {@link AccessToken} con el valor firmado, su identificador (jti), el código
 * de sesión (sid) y las fechas de emisión y expiración.
 */
@Component
public class AccessTokenPortImpl extends AccessTokenPort {

	private final SecretKey key;
	private final long expirationMs;

	public AccessTokenPortImpl(
		@Value("${jwt.secret:cambiar-por-una-clave-secreta-muy-larga-en-produccion}") String secret,
		@Value("${jwt.expiration:86400000}") long expirationMs
	) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;
	}

	@Override
	public AccessToken issue(AccessTokenClaims claims) {
		Instant now = Instant.now();
		Instant expiresAt = now.plusMillis(expirationMs);
		String tokenId = UUID.randomUUID().toString();
		String sessionCode = claims.sessionCode().value();

		String jwt = Jwts.builder()
			.setSubject(claims.subject().value())
			.setIssuedAt(Date.from(now))
			.setExpiration(Date.from(expiresAt))
			.setId(tokenId)
			.claim("sid", sessionCode)
			.claim("auth", claims.authenticationType().name())
			.signWith(key, SignatureAlgorithm.HS256)
			.compact();

		AccessToken accessToken = new AccessToken(
			jwt,
			new Code(tokenId),
			new Code(sessionCode),
			now,
			expiresAt
		);

		return accessToken;
	}
}
