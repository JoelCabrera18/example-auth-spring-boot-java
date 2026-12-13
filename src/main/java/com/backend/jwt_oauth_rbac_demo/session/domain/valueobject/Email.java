package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import java.util.Locale;
import java.util.regex.Pattern;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.EmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidEmailException;

public record Email(String value) {

	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

	public Email {
		if (value == null || value.isBlank()) {
			throw new EmailRequiredException("El correo no puede ser nulo ni vacío");
		}
		String normalized = value.trim().toLowerCase(Locale.ROOT);
		if (!EMAIL_PATTERN.matcher(normalized).matches()) {
			throw new InvalidEmailException("El correo no tiene un formato válido");
		}
		value = normalized;
	}

	public static Email of(String value) {
		return new Email(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
