package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

public record Password(String value) {

	public Password {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("La contraseña no puede ser nula ni vacía");
		}
		value = value.trim();
		if (value.length() < 8) {
			throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
		}
	}

	public static Password of(String value) {
		return new Password(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
