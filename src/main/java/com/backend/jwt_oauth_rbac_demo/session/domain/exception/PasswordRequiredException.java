package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PasswordRequiredException extends DomainException {

	public PasswordRequiredException(String message) {
		super(message);
	}

	public PasswordRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
