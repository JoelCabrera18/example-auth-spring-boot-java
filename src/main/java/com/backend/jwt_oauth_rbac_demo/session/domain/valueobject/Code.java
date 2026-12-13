package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import java.util.UUID;
import java.util.regex.Pattern;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidCodeException;

/**
 * Identificador de negocio (UUID) usado para sesiones, personas, credenciales
 * e identificadores de access token.
 */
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

	public static Code generate() {
		return new Code(UUID.randomUUID().toString());
	}

	@Override
	public String toString() {
		return value;
	}
}
