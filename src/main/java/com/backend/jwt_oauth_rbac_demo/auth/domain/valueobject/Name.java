package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

public record Name(String value) {

	private static final int MAX_LENGTH = 100;

	public Name {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío");
		}
		String trimmed = value.trim();
		if (trimmed.length() > MAX_LENGTH) {
			throw new IllegalArgumentException("El nombre no puede exceder los 100 caracteres");
		}
		value = trimmed;
	}

	public static Name of(String value) {
		return new Name(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
