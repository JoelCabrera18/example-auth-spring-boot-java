package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionPersonRequiredException extends DomainException {

	public SessionPersonRequiredException(String message) {
		super(message);
	}

	public SessionPersonRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
