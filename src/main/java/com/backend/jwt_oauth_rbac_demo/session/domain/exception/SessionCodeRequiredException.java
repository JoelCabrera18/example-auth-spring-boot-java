package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionCodeRequiredException extends DomainException {

	public SessionCodeRequiredException(String message) {
		super(message);
	}

	public SessionCodeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
