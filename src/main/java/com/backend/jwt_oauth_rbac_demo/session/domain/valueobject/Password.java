package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PasswordRequiredException;

/**
 * Contraseña en texto plano. Solo existe en memoria durante la autenticación.
 */
public record Password(String value) {

	public Password {
		if (value == null || value.isBlank()) {
			throw new PasswordRequiredException("La contraseña no puede ser nula ni vacía");
		}
	}

	public static Password of(String value) {
		return new Password(value);
	}

	@Override
	public String toString() {
		return "Password[****]";
	}
}
