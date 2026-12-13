package com.backend.jwt_oauth_rbac_demo.session.domain.port;

/**
 * Puerto de salida: hash y verificación de secretos en texto plano
 * (contraseñas y refresh tokens).
 */
public abstract class HashPort {

	public abstract String hash(String plainText);

	public abstract boolean matches(String plainText, String hash);
}
