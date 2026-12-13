package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.InvalidCodeException;

import java.util.regex.Pattern;

public record Code(String value) {

	private static final Pattern UUID_PATTERN = Pattern.compile(
		"^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
	);

	public Code {
		if (value == null || value.isBlank()) {
			throw new CodeRequiredException("El code no puede ser nulo ni vacío");
		}
		String trimmed = value.trim();
		if (!UUID_PATTERN.matcher(trimmed).matches()) {
			throw new InvalidCodeException("El code debe ser un UUID válido");
		}
		value = trimmed;
	}

	public static Code of(String value) {
		return new Code(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
