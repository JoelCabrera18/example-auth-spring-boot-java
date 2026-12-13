package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class InvalidAccessTokenException extends DomainException {

	public InvalidAccessTokenException(String message) {
		super(message);
	}

	public InvalidAccessTokenException(String message, Throwable cause) {
		super(message, cause);
	}
}
