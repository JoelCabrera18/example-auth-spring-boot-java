package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;

/**
 * Implementación del puerto de hash usando BCrypt.
 *
 * Se usa para hashear contraseñas y refresh tokens antes de persistirlos.
 * Nunca se almacena texto plano; solo se guarda el hash generado por este puerto.
 */
@Component
public class HashPortImpl extends HashPort {

	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Override
	public String hash(String plainText) {
		return encoder.encode(plainText);
	}

	@Override
	public boolean matches(String plainText, String hash) {
		return encoder.matches(plainText, hash);
	}
}
