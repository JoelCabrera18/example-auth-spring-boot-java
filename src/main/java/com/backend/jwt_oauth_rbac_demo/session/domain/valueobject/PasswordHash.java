package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PasswordHashRequiredException;

/**
 * Hash de contraseña. Nunca se expone fuera del dominio.
 */
public record PasswordHash(String value) {

	public PasswordHash {
		if (value == null || value.isBlank()) {
			throw new PasswordHashRequiredException("El hash de contraseña no puede ser nulo ni vacío");
		}
	}

	public static PasswordHash of(String value) {
		return new PasswordHash(value);
	}

	@Override
	public String toString() {
		return "PasswordHash[****]";
	}
}
