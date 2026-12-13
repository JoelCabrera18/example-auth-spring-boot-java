package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.RefreshTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

/**
 * Implementación del puerto de generación de refresh tokens.
 *
 * Genera un refresh token opaco de alta entropía (mínimo 32 caracteres) junto
 * con su hash para almacenamiento. El valor en texto plano se devuelve una
 * sola vez al cliente; el backend solo conserva el hash.
 */
@Component
public class RefreshTokenPortImpl extends RefreshTokenPort {

	private static final int TOKEN_LENGTH = 48;
	private static final SecureRandom secureRandom = new SecureRandom();
	private static final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

	private final HashPort hashPort;

	public RefreshTokenPortImpl(HashPort hashPort) {
		this.hashPort = hashPort;
	}

	@Override
	public GeneratedRefreshToken generate() {
		byte[] randomBytes = new byte[TOKEN_LENGTH];
		secureRandom.nextBytes(randomBytes);
		String tokenValue = encoder.encodeToString(randomBytes);

		RefreshToken token = new RefreshToken(tokenValue);
		RefreshTokenHash hash = new RefreshTokenHash(hashPort.hash(tokenValue));

		return new GeneratedRefreshToken(token, hash);
	}
}
