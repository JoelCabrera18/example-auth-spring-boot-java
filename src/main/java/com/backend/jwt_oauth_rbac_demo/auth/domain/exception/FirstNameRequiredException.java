package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class FirstNameRequiredException extends DomainException {

	public FirstNameRequiredException(String message) {
		super(message);
	}

	public FirstNameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
