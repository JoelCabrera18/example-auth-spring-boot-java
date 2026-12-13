package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class InvalidNameException extends DomainException {

	public InvalidNameException(String message) {
		super(message);
	}

	public InvalidNameException(String message, Throwable cause) {
		super(message, cause);
	}
}
