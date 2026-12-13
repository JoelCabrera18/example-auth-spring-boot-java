package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class InvalidPasswordHashException extends DomainException {

	public InvalidPasswordHashException(String message) {
		super(message);
	}

	public InvalidPasswordHashException(String message, Throwable cause) {
		super(message, cause);
	}
}
