package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PersonFirstNameRequiredException extends DomainException {

	public PersonFirstNameRequiredException(String message) {
		super(message);
	}

	public PersonFirstNameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
