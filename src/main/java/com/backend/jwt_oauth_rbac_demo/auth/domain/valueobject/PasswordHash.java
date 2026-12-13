package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

public record PasswordHash(String value) {

	public PasswordHash {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("El hash de contraseña no puede ser nulo ni vacío");
		}
		value = value.trim();
	}

	public static PasswordHash of(String value) {
		return new PasswordHash(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
