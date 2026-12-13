package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class RefreshTokenRequiredException extends DomainException {

	public RefreshTokenRequiredException(String message) {
		super(message);
	}

	public RefreshTokenRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
