package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionInvalidExpirationException extends DomainException {

	public SessionInvalidExpirationException(String message) {
		super(message);
	}

	public SessionInvalidExpirationException(String message, Throwable cause) {
		super(message, cause);
	}
}
