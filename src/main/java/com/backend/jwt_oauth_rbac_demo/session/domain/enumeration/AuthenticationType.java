package com.backend.jwt_oauth_rbac_demo.session.domain.enumeration;

/**
 * Origen de la autenticación que abrió la sesión.
 */
public enum AuthenticationType {

	LOCAL,
	GOOGLE,
	MICROSOFT;

	public boolean isLocal() {
		return this == LOCAL;
	}

	public boolean isSocial() {
		return this == GOOGLE || this == MICROSOFT;
	}

	public boolean isOAuth() {
		return !isLocal();
	}
}
