package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PersonEmailRequiredException extends DomainException {

	public PersonEmailRequiredException(String message) {
		super(message);
	}

	public PersonEmailRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
