package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

/**
 * Base de las excepciones de dominio del contexto Session.
 */
public class DomainException extends RuntimeException {

	public DomainException(String message) {
		super(message);
	}

	public DomainException(String message, Throwable cause) {
		super(message, cause);
	}
}
