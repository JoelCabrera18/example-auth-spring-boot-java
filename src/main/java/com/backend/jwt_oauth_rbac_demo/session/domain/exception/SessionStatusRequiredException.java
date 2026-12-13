package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionStatusRequiredException extends DomainException {

	public SessionStatusRequiredException(String message) {
		super(message);
	}

	public SessionStatusRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
