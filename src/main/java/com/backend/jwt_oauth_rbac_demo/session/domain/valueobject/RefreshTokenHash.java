package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenHashRequiredException;

/**
 * Hash del refresh token. Es lo único que la sesión persiste.
 */
public record RefreshTokenHash(String value) {

	public RefreshTokenHash {
		if (value == null || value.isBlank()) {
			throw new RefreshTokenHashRequiredException("El hash del refresh token no puede ser nulo ni vacío");
		}
	}

	public static RefreshTokenHash of(String value) {
		return new RefreshTokenHash(value);
	}

	@Override
	public String toString() {
		return "RefreshTokenHash[****]";
	}
}
