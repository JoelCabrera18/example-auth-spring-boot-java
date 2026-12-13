package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidNameException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.NameRequiredException;

public record Name(String value) {

	private static final int MAX_LENGTH = 100;

	public Name {
		if (value == null || value.isBlank()) {
			throw new NameRequiredException("El nombre no puede ser nulo ni vacío");
		}
		String trimmed = value.trim();
		if (trimmed.length() > MAX_LENGTH) {
			throw new InvalidNameException("El nombre no puede superar " + MAX_LENGTH + " caracteres");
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
