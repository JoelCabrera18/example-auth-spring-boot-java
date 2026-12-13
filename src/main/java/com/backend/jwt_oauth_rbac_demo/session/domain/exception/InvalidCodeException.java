package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class InvalidCodeException extends DomainException {

	public InvalidCodeException(String message) {
		super(message);
	}

	public InvalidCodeException(String message, Throwable cause) {
		super(message, cause);
	}
}
