package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CredentialAuthenticationTypeRequiredException extends DomainException {

	public CredentialAuthenticationTypeRequiredException(String message) {
		super(message);
	}

	public CredentialAuthenticationTypeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
