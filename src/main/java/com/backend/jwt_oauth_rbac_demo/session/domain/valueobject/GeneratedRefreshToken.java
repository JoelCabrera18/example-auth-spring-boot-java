package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenHashRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenRequiredException;

/**
 * Par que devuelve el puerto generador de refresh tokens.
 */
public record GeneratedRefreshToken(RefreshToken token, RefreshTokenHash hash) {

	public GeneratedRefreshToken {
		if (token == null) {
			throw new RefreshTokenRequiredException("El refresh token no puede ser nulo");
		}
		if (hash == null) {
			throw new RefreshTokenHashRequiredException("El hash del refresh token no puede ser nulo");
		}
	}

	@Override
	public String toString() {
		return "GeneratedRefreshToken[****]";
	}
}
