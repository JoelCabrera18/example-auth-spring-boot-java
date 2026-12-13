package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionAuthenticationTypeRequiredException extends DomainException {

	public SessionAuthenticationTypeRequiredException(String message) {
		super(message);
	}

	public SessionAuthenticationTypeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
