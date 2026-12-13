package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class PersonEmailRequiredException extends DomainException {

	public PersonEmailRequiredException(String message) {
		super(message);
	}

	public PersonEmailRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
