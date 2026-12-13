package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class EmailRequiredException extends DomainException {

	public EmailRequiredException(String message) {
		super(message);
	}

	public EmailRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
