package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class InvalidCredentialsException extends DomainException {

	public InvalidCredentialsException(String message) {
		super(message);
	}

	public InvalidCredentialsException(String message, Throwable cause) {
		super(message, cause);
	}
}
