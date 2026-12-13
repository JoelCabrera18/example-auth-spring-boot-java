package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.AccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Implementación del puerto de emisión de access token usando JWT (JJWT).
 *
 * Firma un JWT con los claims de {@link AccessTokenClaims} y devuelve un
 * {@link AccessToken} con el valor firmado, su identificador (jti), el código
 * de sesión (sid) y las fechas de emisión y expiración.
 *
 * Este adaptador no decide la ventana del token: el identificador, la emisión
 * y la expiración salen de los claims que entrega el caso de uso, que ya las
 * acota a la expiración de la sesión.
 */
@Component
public class AccessTokenPortImpl extends AccessTokenPort {

	private final SecretKey key;

	public AccessTokenPortImpl(@Value("${jwt.secret}") String secret) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public AccessToken issue(AccessTokenClaims claims) {
		Instant issuedAt = claims.issuedAt();
		Instant expiresAt = claims.expiresAt();
		Code tokenId = claims.tokenId();

		String jwt = Jwts.builder()
			.setSubject(claims.subject().value())
			.setIssuedAt(Date.from(issuedAt))
			.setExpiration(Date.from(expiresAt))
			.setId(tokenId.value())
			.claim("sid", claims.sessionCode().value())
			.claim("auth", claims.authenticationType().name())
			.signWith(key, SignatureAlgorithm.HS256)
			.compact();

		return new AccessToken(jwt, tokenId, claims.sessionCode(), issuedAt, expiresAt);
	}
}
