package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CredentialIdRequiredException extends DomainException {

	public CredentialIdRequiredException(String message) {
		super(message);
	}

	public CredentialIdRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
