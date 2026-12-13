package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CredentialPersonRequiredException extends DomainException {

	public CredentialPersonRequiredException(String message) {
		super(message);
	}

	public CredentialPersonRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
