package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

public record Email(String value) {

	public Email {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Email no puede ser nulo ni vacío");
		}
		String trimmed = value.trim();
		if (!trimmed.contains("@")) {
			throw new IllegalArgumentException("Email debe contener el símbolo '@'");
		}
		String[] parts = trimmed.split("@", -1);
		if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
			throw new IllegalArgumentException("Email debe tener parte local y dominio no vacíos");
		}
		value = trimmed;
	}

	public static Email of(String value) {
		return new Email(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
