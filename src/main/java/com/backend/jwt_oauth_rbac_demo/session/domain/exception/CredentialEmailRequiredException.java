package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CredentialEmailRequiredException extends DomainException {

	public CredentialEmailRequiredException(String message) {
		super(message);
	}

	public CredentialEmailRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
