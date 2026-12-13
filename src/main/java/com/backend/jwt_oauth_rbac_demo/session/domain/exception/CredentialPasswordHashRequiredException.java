package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CredentialPasswordHashRequiredException extends DomainException {

	public CredentialPasswordHashRequiredException(String message) {
		super(message);
	}

	public CredentialPasswordHashRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
