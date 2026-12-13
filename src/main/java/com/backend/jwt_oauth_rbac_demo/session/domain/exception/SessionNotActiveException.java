package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionNotActiveException extends DomainException {

	public SessionNotActiveException(String message) {
		super(message);
	}

	public SessionNotActiveException(String message, Throwable cause) {
		super(message, cause);
	}
}
