package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CodeRequiredException extends DomainException {

	public CodeRequiredException(String message) {
		super(message);
	}

	public CodeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
