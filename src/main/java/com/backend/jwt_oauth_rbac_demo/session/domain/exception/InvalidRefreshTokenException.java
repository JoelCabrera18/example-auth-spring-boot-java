package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class InvalidRefreshTokenException extends DomainException {

	public InvalidRefreshTokenException(String message) {
		super(message);
	}

	public InvalidRefreshTokenException(String message, Throwable cause) {
		super(message, cause);
	}
}
