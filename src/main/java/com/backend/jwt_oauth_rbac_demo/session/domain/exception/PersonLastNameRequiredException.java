package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PersonLastNameRequiredException extends DomainException {

	public PersonLastNameRequiredException(String message) {
		super(message);
	}

	public PersonLastNameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
