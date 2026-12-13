package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class LastNameRequiredException extends DomainException {

	public LastNameRequiredException(String message) {
		super(message);
	}

	public LastNameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
