package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PersonCodeRequiredException extends DomainException {

	public PersonCodeRequiredException(String message) {
		super(message);
	}

	public PersonCodeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
