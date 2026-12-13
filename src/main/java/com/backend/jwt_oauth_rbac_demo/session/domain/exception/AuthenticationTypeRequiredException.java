package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class AuthenticationTypeRequiredException extends DomainException {

	public AuthenticationTypeRequiredException(String message) {
		super(message);
	}

	public AuthenticationTypeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
