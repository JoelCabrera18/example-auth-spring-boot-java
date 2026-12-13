package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidRefreshTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenRequiredException;

/**
 * Refresh token opaco de alta entropía. Solo existe en texto plano en la
 * respuesta al cliente; el backend persiste únicamente su hash.
 */
public record RefreshToken(String value) {

	private static final int MIN_LENGTH = 32;

	public RefreshToken {
		if (value == null || value.isBlank()) {
			throw new RefreshTokenRequiredException("El refresh token no puede ser nulo ni vacío");
		}
		String trimmed = value.trim();
		if (trimmed.length() < MIN_LENGTH || trimmed.chars().anyMatch(Character::isWhitespace)) {
			throw new InvalidRefreshTokenException("El refresh token debe tener al menos " + MIN_LENGTH + " caracteres sin espacios");
		}
		value = trimmed;
	}

	public static RefreshToken of(String value) {
		return new RefreshToken(value);
	}

	@Override
	public String toString() {
		return "RefreshToken[****]";
	}
}
