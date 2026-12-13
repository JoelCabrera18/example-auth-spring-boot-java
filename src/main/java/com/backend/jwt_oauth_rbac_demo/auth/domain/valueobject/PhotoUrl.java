package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import java.net.MalformedURLException;
import java.net.URL;

public record PhotoUrl(String value) {

	public PhotoUrl {
		String resolved = null;
		if (value != null) {
			if (value.isBlank()) {
				throw new IllegalArgumentException("La URL de la foto no puede estar en blanco");
			}
			String trimmed = value.trim();
			try {
				new URL(trimmed);
			} catch (MalformedURLException ex) {
				throw new IllegalArgumentException("La URL de la foto no es válida: " + trimmed, ex);
			}
			resolved = trimmed;
		}
		value = resolved;
	}

	public static PhotoUrl of(String value) {
		return new PhotoUrl(value);
	}

	@Override
	public String toString() {
		return value == null ? "" : value;
	}
}
