package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PasswordHashRequiredException extends DomainException {

	public PasswordHashRequiredException(String message) {
		super(message);
	}

	public PasswordHashRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
