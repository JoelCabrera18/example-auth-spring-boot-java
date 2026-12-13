package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class InvalidEmailException extends DomainException {

	public InvalidEmailException(String message) {
		super(message);
	}

	public InvalidEmailException(String message, Throwable cause) {
		super(message, cause);
	}
}
