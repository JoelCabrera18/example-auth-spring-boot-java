package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class RefreshTokenHashRequiredException extends DomainException {

	public RefreshTokenHashRequiredException(String message) {
		super(message);
	}

	public RefreshTokenHashRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
