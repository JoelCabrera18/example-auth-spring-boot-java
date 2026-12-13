package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionInvalidStateException extends DomainException {

	public SessionInvalidStateException(String message) {
		super(message);
	}

	public SessionInvalidStateException(String message, Throwable cause) {
		super(message, cause);
	}
}
