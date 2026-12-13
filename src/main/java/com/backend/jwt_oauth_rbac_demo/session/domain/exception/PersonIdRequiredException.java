package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PersonIdRequiredException extends DomainException {

	public PersonIdRequiredException(String message) {
		super(message);
	}

	public PersonIdRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
