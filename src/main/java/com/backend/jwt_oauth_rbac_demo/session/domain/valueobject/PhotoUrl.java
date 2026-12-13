package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidPhotoUrlException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PhotoUrlRequiredException;

public record PhotoUrl(String value) {

	private static final int MAX_LENGTH = 500;

	public PhotoUrl {
		if (value == null || value.isBlank()) {
			throw new PhotoUrlRequiredException("La URL de la foto no puede ser nula ni vacía");
		}
		String trimmed = value.trim();
		if (trimmed.length() > MAX_LENGTH) {
			throw new InvalidPhotoUrlException("La URL de la foto no puede superar " + MAX_LENGTH + " caracteres");
		}
		if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
			throw new InvalidPhotoUrlException("La URL de la foto debe usar el esquema http o https");
		}
		value = trimmed;
	}

	public static PhotoUrl of(String value) {
		return new PhotoUrl(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
