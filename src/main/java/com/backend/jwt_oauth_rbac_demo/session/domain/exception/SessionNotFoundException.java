package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionNotFoundException extends DomainException {

	public SessionNotFoundException(String message) {
		super(message);
	}

	public SessionNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}
}
