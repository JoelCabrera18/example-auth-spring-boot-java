package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class NameRequiredException extends DomainException {

	public NameRequiredException(String message) {
		super(message);
	}

	public NameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
